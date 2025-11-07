package com.example.resource.servlet;

import com.example.resource.dao.ResourceDao;
import com.example.resource.dao.ResourceDaoImpl;
import com.example.resource.model.Resource;
import com.example.resource.model.User;
import com.example.resource.util.FileUtil;
import com.example.resource.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.File;
import java.io.IOException;

/**
 * 资源编辑 Servlet
 * 处理资源的新增、修改、删除操作
 */
@WebServlet("/resource/edit")
@MultipartConfig  // 支持文件上传
public class ResourceEditServlet extends HttpServlet {
    
    private ResourceDao resourceDao = new ResourceDaoImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        
        String action = request.getParameter("action");
        String idStr = request.getParameter("id");
        
        if ("add".equals(action)) {
            // 显示新增页面
            request.setAttribute("action", "add");
            request.getRequestDispatcher("/WEB-INF/views/resource_edit.html").forward(request, response);
        } else if ("edit".equals(action) && idStr != null) {
            // 显示编辑页面
            try {
                int id = Integer.parseInt(idStr);
                Resource resource = resourceDao.findById(id);
                if (resource != null) {
                    request.setAttribute("action", "edit");
                    request.setAttribute("resource", resource);
                    request.getRequestDispatcher("/WEB-INF/views/resource_edit.html").forward(request, response);
                } else {
                    response.sendRedirect(request.getContextPath() + "/resource/list?error=资源不存在");
                }
            } catch (NumberFormatException e) {
                response.sendRedirect(request.getContextPath() + "/resource/list?error=参数错误");
            }
        } else if ("delete".equals(action) && idStr != null) {
            // 删除资源
            deleteResource(request, response, idStr);
        } else {
            response.sendRedirect(request.getContextPath() + "/resource/list");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        
        String action = request.getParameter("action");
        
        if ("add".equals(action)) {
            addResource(request, response);
        } else if ("edit".equals(action)) {
            updateResource(request, response);
        }
    }
    
    /**
     * 新增资源
     */
    private void addResource(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        User currentUser = SessionUtil.getCurrentUser(request);
        
        // 获取表单数据
        String resourceCode = request.getParameter("resourceCode");
        String resourceName = request.getParameter("resourceName");
        String category = request.getParameter("category");
        
        // 验证必填项
        if (resourceCode == null || resourceCode.trim().isEmpty() || 
            resourceName == null || resourceName.trim().isEmpty()) {
            request.setAttribute("errorMessage", "资源编号和资源名称不能为空！");
            request.setAttribute("action", "add");
            request.getRequestDispatcher("/WEB-INF/views/resource_edit.html").forward(request, response);
            return;
        }
        
        // 检查资源编号是否已存在
        Resource existingResource = resourceDao.findByResourceCode(resourceCode);
        if (existingResource != null) {
            request.setAttribute("errorMessage", "资源编号已存在！");
            request.setAttribute("action", "add");
            request.getRequestDispatcher("/WEB-INF/views/resource_edit.html").forward(request, response);
            return;
        }
        
        // 处理文件上传
        String attachmentPath = null;
        Part filePart = request.getPart("attachment");
        if (filePart != null && filePart.getSize() > 0) {
            String uploadPath = getServletContext().getRealPath("/") + "uploads";
            attachmentPath = FileUtil.uploadFile(filePart, uploadPath);
        }
        
        // 创建资源对象
        Resource resource = new Resource();
        resource.setResourceCode(resourceCode);
        resource.setResourceName(resourceName);
        resource.setCategory(category);
        resource.setAttachmentPath(attachmentPath);
        resource.setStatus("正常");
        resource.setCreatedBy(currentUser.getId());
        resource.setUpdatedBy(currentUser.getId());
        
        // 插入数据库
        int result = resourceDao.insert(resource);
        
        if (result > 0) {
            response.sendRedirect(request.getContextPath() + "/resource/list?success=新增成功");
        } else {
            request.setAttribute("errorMessage", "新增失败，请重试！");
            request.setAttribute("action", "add");
            request.getRequestDispatcher("/WEB-INF/views/resource_edit.html").forward(request, response);
        }
    }
    
    /**
     * 修改资源
     */
    private void updateResource(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        User currentUser = SessionUtil.getCurrentUser(request);
        
        String idStr = request.getParameter("id");
        String resourceName = request.getParameter("resourceName");
        String category = request.getParameter("category");
        
        try {
            int id = Integer.parseInt(idStr);
            Resource resource = resourceDao.findById(id);
            
            if (resource == null) {
                response.sendRedirect(request.getContextPath() + "/resource/list?error=资源不存在");
                return;
            }
            
            // 更新基本信息
            resource.setResourceName(resourceName);
            resource.setCategory(category);
            resource.setUpdatedBy(currentUser.getId());
            
            // 处理文件上传（如果有新文件）
            Part filePart = request.getPart("attachment");
            if (filePart != null && filePart.getSize() > 0) {
                // 删除旧文件
                if (resource.getAttachmentPath() != null) {
                    String oldFilePath = getServletContext().getRealPath("/") + "uploads" + File.separator + resource.getAttachmentPath();
                    FileUtil.deleteFile(oldFilePath);
                }
                
                // 上传新文件
                String uploadPath = getServletContext().getRealPath("/") + "uploads";
                String attachmentPath = FileUtil.uploadFile(filePart, uploadPath);
                resource.setAttachmentPath(attachmentPath);
            }
            
            // 更新数据库
            int result = resourceDao.update(resource);
            
            if (result > 0) {
                response.sendRedirect(request.getContextPath() + "/resource/list?success=修改成功");
            } else {
                request.setAttribute("errorMessage", "修改失败，请重试！");
                request.setAttribute("action", "edit");
                request.setAttribute("resource", resource);
                request.getRequestDispatcher("/WEB-INF/views/resource_edit.html").forward(request, response);
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/resource/list?error=参数错误");
        }
    }
    
    /**
     * 删除资源
     */
    private void deleteResource(HttpServletRequest request, HttpServletResponse response, String idStr) 
            throws IOException {
        try {
            int id = Integer.parseInt(idStr);
            Resource resource = resourceDao.findById(id);
            
            if (resource != null) {
                // 删除附件文件
                if (resource.getAttachmentPath() != null) {
                    String filePath = getServletContext().getRealPath("/") + "uploads" + File.separator + resource.getAttachmentPath();
                    FileUtil.deleteFile(filePath);
                }
                
                // 软删除（将状态改为"已删除"）
                int result = resourceDao.delete(id);
                
                if (result > 0) {
                    response.sendRedirect(request.getContextPath() + "/resource/list?success=删除成功");
                } else {
                    response.sendRedirect(request.getContextPath() + "/resource/list?error=删除失败");
                }
            } else {
                response.sendRedirect(request.getContextPath() + "/resource/list?error=资源不存在");
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/resource/list?error=参数错误");
        }
    }
}
