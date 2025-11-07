package com.example.resource.servlet;

import com.example.resource.dao.ResourceDao;
import com.example.resource.dao.ResourceDaoImpl;
import com.example.resource.model.Resource;
import com.example.resource.model.User;
import com.example.resource.util.ExcelUtil;
import com.example.resource.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 资源列表 Servlet
 * 处理资源列表查询、分页、导出等功能
 */
@WebServlet("/resource/list")
public class ResourceListServlet extends HttpServlet {
    
    private ResourceDao resourceDao = new ResourceDaoImpl();
    private static final int PAGE_SIZE = 10;  // 每页显示10条记录

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        
        // 检查是否为导出操作
        String export = request.getParameter("export");
        if ("excel".equals(export)) {
            exportExcel(request, response);
            return;
        }
        
        // 获取查询参数
        String resourceName = request.getParameter("resourceName");
        String category = request.getParameter("category");
        String startTimeStr = request.getParameter("startTime");
        String endTimeStr = request.getParameter("endTime");
        String pageStr = request.getParameter("page");
        
        int currentPage = 1;
        if (pageStr != null && !pageStr.isEmpty()) {
            try {
                currentPage = Integer.parseInt(pageStr);
                if (currentPage < 1) currentPage = 1;
            } catch (NumberFormatException e) {
                currentPage = 1;
            }
        }
        
        // 解析日期
        Date startTime = null;
        Date endTime = null;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        try {
            if (startTimeStr != null && !startTimeStr.isEmpty()) {
                startTime = sdf.parse(startTimeStr);
            }
            if (endTimeStr != null && !endTimeStr.isEmpty()) {
                endTime = sdf.parse(endTimeStr);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // 计算偏移量
        int offset = (currentPage - 1) * PAGE_SIZE;
        
        // 查询资源列表
        List<Resource> resources;
        int totalCount;
        
        if ((resourceName != null && !resourceName.isEmpty()) || 
            (category != null && !category.isEmpty()) || 
            startTime != null || endTime != null) {
            // 条件查询
            resources = resourceDao.findByConditions(resourceName, category, startTime, endTime, offset, PAGE_SIZE);
            totalCount = resourceDao.countByConditions(resourceName, category, startTime, endTime);
        } else {
            // 全部查询
            resources = resourceDao.findByPage(offset, PAGE_SIZE);
            totalCount = resourceDao.count();
        }
        
        // 计算总页数
        int totalPages = (int) Math.ceil((double) totalCount / PAGE_SIZE);
        
        // 获取当前用户角色
        User currentUser = SessionUtil.getCurrentUser(request);
        boolean isAdmin = SessionUtil.isAdmin(request);
        
        // 设置请求属性
        request.setAttribute("resources", resources);
        request.setAttribute("currentPage", currentPage);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalCount", totalCount);
        request.setAttribute("isAdmin", isAdmin);
        request.setAttribute("currentUser", currentUser);
        
        // 保留查询参数
        request.setAttribute("resourceName", resourceName);
        request.setAttribute("category", category);
        request.setAttribute("startTime", startTimeStr);
        request.setAttribute("endTime", endTimeStr);
        
        // 转发到列表页面
        request.getRequestDispatcher("/WEB-INF/views/resource_list.html").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        doGet(request, response);
    }
    
    /**
     * 导出 Excel
     */
    private void exportExcel(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        request.setCharacterEncoding("UTF-8");
        
        // 获取查询参数（导出当前查询结果）
        String resourceName = request.getParameter("resourceName");
        String category = request.getParameter("category");
        String startTimeStr = request.getParameter("startTime");
        String endTimeStr = request.getParameter("endTime");
        
        // 解析日期
        Date startTime = null;
        Date endTime = null;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        try {
            if (startTimeStr != null && !startTimeStr.isEmpty()) {
                startTime = sdf.parse(startTimeStr);
            }
            if (endTimeStr != null && !endTimeStr.isEmpty()) {
                endTime = sdf.parse(endTimeStr);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // 查询所有符合条件的资源（不分页）
        List<Resource> resources;
        if ((resourceName != null && !resourceName.isEmpty()) || 
            (category != null && !category.isEmpty()) || 
            startTime != null || endTime != null) {
            resources = resourceDao.findByConditions(resourceName, category, startTime, endTime, 0, Integer.MAX_VALUE);
        } else {
            resources = resourceDao.findByPage(0, Integer.MAX_VALUE);
        }
        
        // 准备导出数据
        String[] headers = {"资源编号", "资源名称", "类别", "上传时间", "状态", "创建人"};
        List<List<String>> data = new ArrayList<>();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        
        for (Resource resource : resources) {
            List<String> row = new ArrayList<>();
            row.add(resource.getResourceCode());
            row.add(resource.getResourceName());
            row.add(resource.getCategory());
            row.add(resource.getUploadTime() != null ? dateFormat.format(resource.getUploadTime()) : "");
            row.add(resource.getStatus());
            row.add(resource.getCreatedByName() != null ? resource.getCreatedByName() : "");
            data.add(row);
        }
        
        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("UTF-8");
        String fileName = "resources_" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + ".xlsx";
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
        
        // 导出 Excel
        OutputStream outputStream = response.getOutputStream();
        ExcelUtil.exportExcel(headers, data, outputStream);
        outputStream.flush();
        outputStream.close();
    }
}
