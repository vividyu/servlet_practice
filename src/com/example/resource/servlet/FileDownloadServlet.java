package com.example.resource.servlet;

import com.example.resource.dao.ResourceDao;
import com.example.resource.dao.ResourceDaoImpl;
import com.example.resource.model.Resource;
import com.example.resource.util.FileUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;

/**
 * 文件下载 Servlet
 * 处理资源附件的下载
 */
@WebServlet("/resource/download")
public class FileDownloadServlet extends HttpServlet {
    
    private ResourceDao resourceDao = new ResourceDaoImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String idStr = request.getParameter("id");
        
        if (idStr == null || idStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "缺少资源ID参数");
            return;
        }
        
        try {
            int id = Integer.parseInt(idStr);
            Resource resource = resourceDao.findById(id);
            
            if (resource == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "资源不存在");
                return;
            }
            
            String attachmentPath = resource.getAttachmentPath();
            if (attachmentPath == null || attachmentPath.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "该资源没有附件");
                return;
            }
            
            // 构建完整的文件路径
            String filePath = getServletContext().getRealPath("/") + "uploads" + File.separator + attachmentPath;
            File file = new File(filePath);
            
            if (!file.exists() || !file.isFile()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "附件文件不存在");
                return;
            }
            
            // 设置响应头
            String mimeType = FileUtil.getMimeType(attachmentPath);
            response.setContentType(mimeType);
            response.setCharacterEncoding("UTF-8");
            response.setContentLengthLong(file.length());
            
            // 设置下载文件名（使用资源名称 + 原扩展名）
            String fileName = resource.getResourceName();
            int dotIndex = attachmentPath.lastIndexOf(".");
            if (dotIndex > 0) {
                fileName += attachmentPath.substring(dotIndex);
            }
            
            // 处理中文文件名编码
            fileName = new String(fileName.getBytes("UTF-8"), "ISO-8859-1");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
            
            // 读取文件并输出
            byte[] fileContent = FileUtil.readFile(filePath);
            OutputStream outputStream = response.getOutputStream();
            outputStream.write(fileContent);
            outputStream.flush();
            outputStream.close();
            
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "资源ID参数格式错误");
        } catch (IOException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "文件下载失败");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        doGet(request, response);
    }
}
