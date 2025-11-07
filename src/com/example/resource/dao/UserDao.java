package com.example.resource.dao;

import com.example.resource.model.User;

import java.util.List;

/**
 * 用户数据访问接口
 */
public interface UserDao {
    
    /**
     * 根据用户名和密码查询用户（用于登录）
     * @param username 用户名
     * @param password 加密后的密码
     * @return User 用户对象
     */
    User findByUsernameAndPassword(String username, String password);
    
    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return User 用户对象
     */
    User findByUsername(String username);
    
    /**
     * 根据用户ID查询用户
     * @param id 用户ID
     * @return User 用户对象
     */
    User findById(Integer id);
    
    /**
     * 查询所有用户
     * @return List<User> 用户列表
     */
    List<User> findAll();
    
    /**
     * 插入新用户
     * @param user 用户对象
     * @return 影响的行数
     */
    int insert(User user);
    
    /**
     * 更新用户信息
     * @param user 用户对象
     * @return 影响的行数
     */
    int update(User user);
    
    /**
     * 更新用户密码
     * @param userId 用户ID
     * @param newPassword 新密码（已加密）
     * @return 影响的行数
     */
    int updatePassword(Integer userId, String newPassword);
    
    /**
     * 删除用户
     * @param id 用户ID
     * @return 影响的行数
     */
    int delete(Integer id);
}
