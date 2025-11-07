package com.example.resource.servlet;

import com.example.resource.dao.ResourceDao;
import com.example.resource.dao.ResourceDaoImpl;
import com.example.resource.model.Resource;
import com.example.resource.model.User;
import com.example.resource.util.ExcelUtil;
import com.example.resource.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Excel 导入 Servlet
 * 处理资源批量导入功能
 */
@WebServlet("/resource/import")
@MultipartConfig
public class ResourceImportServlet extends HttpServlet {
    
    private ResourceDao resourceDao = new ResourceDaoImpl();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");
        
        User currentUser = SessionUtil.getCurrentUser(request);
        
        // 获取上传的 Excel 文件
        Part filePart = request.getPart("excelFile");
        
        if (filePart == null || filePart.getSize() == 0) {
            response.sendRedirect(request.getContextPath() + "/resource/list?error=请选择要导入的Excel文件");
            return;
        }
        
        // 解析 Excel 文件
        List<Resource> resources = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();
        int successCount = 0;
        int failCount = 0;
        
        try {
            InputStream inputStream = filePart.getInputStream();
            List<List<String>> excelData = ExcelUtil.readExcel(inputStream);
            
            // 逐行解析数据
            for (int i = 0; i < excelData.size(); i++) {
                List<String> row = excelData.get(i);
                int rowNum = i + 2;  // Excel 行号（从1开始，跳过表头）
                
                try {
                    // 验证列数
                    if (row.size() < 3) {
                        errorMessages.add("第" + rowNum + "行：数据列数不足");
                        failCount++;
                        continue;
                    }
                    
                    String resourceCode = row.get(0).trim();
                    String resourceName = row.get(1).trim();
                    String category = row.get(2).trim();
                    
                    // 验证必填项
                    if (resourceCode.isEmpty() || resourceName.isEmpty()) {
                        errorMessages.add("第" + rowNum + "行：资源编号或资源名称为空");
                        failCount++;
                        continue;
                    }
                    
                    // 检查资源编号是否已存在
                    Resource existingResource = resourceDao.findByResourceCode(resourceCode);
                    if (existingResource != null) {
                        errorMessages.add("第" + rowNum + "行：资源编号'" + resourceCode + "'已存在");
                        failCount++;
                        continue;
                    }
                    
                    // 创建资源对象
                    Resource resource = new Resource();
                    resource.setResourceCode(resourceCode);
                    resource.setResourceName(resourceName);
                    resource.setCategory(category);
                    resource.setStatus("正常");
                    resource.setCreatedBy(currentUser.getId());
                    resource.setUpdatedBy(currentUser.getId());
                    
                    resources.add(resource);
                    
                } catch (Exception e) {
                    errorMessages.add("第" + rowNum + "行：解析错误 - " + e.getMessage());
                    failCount++;
                }
            }
            
            // 批量插入数据库
            if (!resources.isEmpty()) {
                successCount = resourceDao.batchInsert(resources);
                failCount += (resources.size() - successCount);
            }
            
            inputStream.close();
            
        } catch (IOException e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/resource/list?error=Excel文件解析失败");
            return;
        }
        
        // 构建结果消息
        StringBuilder message = new StringBuilder();
        message.append("导入完成！成功：").append(successCount).append("条，失败：").append(failCount).append("条");
        
        if (!errorMessages.isEmpty() && errorMessages.size() <= 10) {
            message.append("。错误详情：");
            for (String error : errorMessages) {
                message.append(error).append("；");
            }
        } else if (!errorMessages.isEmpty()) {
            message.append("。部分错误：");
            for (int i = 0; i < 10 && i < errorMessages.size(); i++) {
                message.append(errorMessages.get(i)).append("；");
            }
            message.append("...");
        }
        
        // 将导入结果存入 Session 并跳转
        request.getSession().setAttribute("importMessage", message.toString());
        response.sendRedirect(request.getContextPath() + "/resource/list");
    }
}
