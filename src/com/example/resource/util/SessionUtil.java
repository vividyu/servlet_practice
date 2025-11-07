package com.example.resource.util;

import com.example.resource.model.User;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * Session 工具类
 * 处理用户会话相关操作
 */
public class SessionUtil {

    // Session 中用户信息的键名
    private static final String USER_KEY = "currentUser";

    /**
     * 将用户信息存入 Session
     * @param request HTTP 请求
     * @param user 用户对象
     */
    public static void setCurrentUser(HttpServletRequest request, User user) {
        HttpSession session = request.getSession();
        session.setAttribute(USER_KEY, user);
    }

    /**
     * 从 Session 中获取当前用户
     * @param request HTTP 请求
     * @return User 用户对象，未登录返回 null
     */
    public static User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        return (User) session.getAttribute(USER_KEY);
    }

    /**
     * 判断用户是否已登录
     * @param request HTTP 请求
     * @return boolean 是否已登录
     */
    public static boolean isLoggedIn(HttpServletRequest request) {
        return getCurrentUser(request) != null;
    }

    /**
     * 判断当前用户是否为管理员
     * @param request HTTP 请求
     * @return boolean 是否为管理员
     */
    public static boolean isAdmin(HttpServletRequest request) {
        User user = getCurrentUser(request);
        if (user == null) {
            return false;
        }
        return user.hasRole("ROLE_ADMIN");
    }

    /**
     * 注销用户（清除 Session）
     * @param request HTTP 请求
     */
    public static void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    /**
     * 检查用户是否有指定角色
     * @param request HTTP 请求
     * @param roleName 角色名称
     * @return boolean 是否拥有该角色
     */
    public static boolean hasRole(HttpServletRequest request, String roleName) {
        User user = getCurrentUser(request);
        if (user == null) {
            return false;
        }
        return user.hasRole(roleName);
    }
}
