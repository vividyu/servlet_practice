package com.example.resource.servlet;

import com.example.resource.dao.UserDao;
import com.example.resource.dao.UserDaoImpl;
import com.example.resource.model.User;
import com.example.resource.util.MD5Util;
import com.example.resource.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 个人信息管理 Servlet
 * 处理用户查看和修改个人信息、修改密码
 */
@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    
    private UserDao userDao = new UserDaoImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // 获取当前登录用户
        User currentUser = SessionUtil.getCurrentUser(request);
        
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        
        // 从数据库重新加载用户信息（确保是最新的）
        User user = userDao.findById(currentUser.getId());
        request.setAttribute("user", user);
        
        // 显示个人信息页面
        request.getRequestDispatcher("/WEB-INF/views/profile.html").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        
        User currentUser = SessionUtil.getCurrentUser(request);
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        
        String action = request.getParameter("action");
        
        if ("updateInfo".equals(action)) {
            // 更新基本信息
            updateBasicInfo(request, response, currentUser);
        } else if ("updatePassword".equals(action)) {
            // 更新密码
            updatePassword(request, response, currentUser);
        }
    }
    
    /**
     * 更新基本信息
     */
    private void updateBasicInfo(HttpServletRequest request, HttpServletResponse response, User currentUser) 
            throws ServletException, IOException {
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        
        // 更新用户信息
        currentUser.setName(name);
        currentUser.setEmail(email);
        currentUser.setPhone(phone);
        
        int result = userDao.update(currentUser);
        
        if (result > 0) {
            // 更新成功，刷新 Session 中的用户信息
            User updatedUser = userDao.findById(currentUser.getId());
            SessionUtil.setCurrentUser(request, updatedUser);
            
            request.setAttribute("successMessage", "基本信息修改成功！");
        } else {
            request.setAttribute("errorMessage", "基本信息修改失败，请重试！");
        }
        
        request.setAttribute("user", currentUser);
        request.getRequestDispatcher("/WEB-INF/views/profile.html").forward(request, response);
    }
    
    /**
     * 更新密码
     */
    private void updatePassword(HttpServletRequest request, HttpServletResponse response, User currentUser) 
            throws ServletException, IOException {
        String oldPassword = request.getParameter("oldPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");
        
        // 验证输入
        if (oldPassword == null || oldPassword.isEmpty() || 
            newPassword == null || newPassword.isEmpty() || 
            confirmPassword == null || confirmPassword.isEmpty()) {
            request.setAttribute("errorMessage", "密码不能为空！");
            request.setAttribute("user", currentUser);
            request.getRequestDispatcher("/WEB-INF/views/profile.html").forward(request, response);
            return;
        }
        
        // 验证新密码和确认密码是否一致
        if (!newPassword.equals(confirmPassword)) {
            request.setAttribute("errorMessage", "两次输入的新密码不一致！");
            request.setAttribute("user", currentUser);
            request.getRequestDispatcher("/WEB-INF/views/profile.html").forward(request, response);
            return;
        }
        
        // 验证旧密码是否正确
        String encryptedOldPassword = MD5Util.md5(oldPassword);
        if (!encryptedOldPassword.equals(currentUser.getPassword())) {
            request.setAttribute("errorMessage", "旧密码错误！");
            request.setAttribute("user", currentUser);
            request.getRequestDispatcher("/WEB-INF/views/profile.html").forward(request, response);
            return;
        }
        
        // 更新密码
        String encryptedNewPassword = MD5Util.md5(newPassword);
        int result = userDao.updatePassword(currentUser.getId(), encryptedNewPassword);
        
        if (result > 0) {
            // 密码修改成功，要求重新登录
            SessionUtil.logout(request);
            response.sendRedirect(request.getContextPath() + "/login?message=密码修改成功，请重新登录");
        } else {
            request.setAttribute("errorMessage", "密码修改失败，请重试！");
            request.setAttribute("user", currentUser);
            request.getRequestDispatcher("/WEB-INF/views/profile.html").forward(request, response);
        }
    }
}
