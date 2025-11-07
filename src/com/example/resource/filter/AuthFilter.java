package com.example.resource.filter;

import com.example.resource.model.User;
import com.example.resource.util.SessionUtil;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 权限控制过滤器
 * 拦截所有受保护的资源，检查用户登录状态和权限
 */
@WebFilter(filterName = "AuthFilter", urlPatterns = {"/resource/*", "/profile"})
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 初始化
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) 
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        
        // 获取请求路径
        String requestURI = request.getRequestURI();
        String contextPath = request.getContextPath();
        String path = requestURI.substring(contextPath.length());
        
        // 检查用户是否登录
        User currentUser = SessionUtil.getCurrentUser(request);
        
        if (currentUser == null) {
            // 未登录，重定向到登录页面
            response.sendRedirect(contextPath + "/login");
            return;
        }
        
        // 检查需要管理员权限的操作
        boolean isAdmin = SessionUtil.isAdmin(request);
        
        // 需要管理员权限的路径和操作
        if (path.startsWith("/resource/edit") || path.startsWith("/resource/import")) {
            String action = request.getParameter("action");
            
            // 新增、修改、删除操作需要管理员权限
            if (!isAdmin && ("add".equals(action) || "edit".equals(action) || "delete".equals(action) || path.contains("import"))) {
                // 无权限，转发到无权限页面
                request.getRequestDispatcher("/WEB-INF/views/no_permission.html").forward(request, response);
                return;
            }
        }
        
        // 已登录且有权限，放行
        filterChain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // 销毁
    }
}
