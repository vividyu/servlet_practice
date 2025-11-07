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
 * 登录 Servlet
 * 处理用户登录请求
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    
    private UserDao userDao = new UserDaoImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // 显示登录页面
        request.getRequestDispatcher("/WEB-INF/views/login.html").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        
        // 验证输入
        if (username == null || username.trim().isEmpty() || 
            password == null || password.trim().isEmpty()) {
            request.setAttribute("error", "用户名和密码不能为空");
            request.getRequestDispatcher("/WEB-INF/views/login.html").forward(request, response);
            return;
        }
        
        // MD5 加密密码
        String encryptedPassword = MD5Util.md5(password);
        
        // 查询用户
        User user = userDao.findByUsernameAndPassword(username, encryptedPassword);
        
        if (user != null) {
            // 登录成功，将用户信息存入 Session
            SessionUtil.setCurrentUser(request, user);
            
            // 跳转到资源列表页面
            response.sendRedirect(request.getContextPath() + "/resource/list");
        } else {
            // 登录失败
            request.setAttribute("error", "用户名或密码错误");
            request.getRequestDispatcher("/WEB-INF/views/login.html").forward(request, response);
        }
    }
}
