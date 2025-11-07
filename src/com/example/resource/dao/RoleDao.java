package com.example.resource.dao;

import com.example.resource.model.Role;

import java.util.List;
import java.util.Set;

/**
 * 角色数据访问接口
 */
public interface RoleDao {
    
    /**
     * 根据用户ID查询该用户的所有角色
     * @param userId 用户ID
     * @return Set<Role> 角色集合
     */
    Set<Role> findRolesByUserId(Integer userId);
    
    /**
     * 根据角色ID查询角色
     * @param id 角色ID
     * @return Role 角色对象
     */
    Role findById(Integer id);
    
    /**
     * 根据角色名称查询角色
     * @param roleName 角色名称
     * @return Role 角色对象
     */
    Role findByRoleName(String roleName);
    
    /**
     * 查询所有角色
     * @return List<Role> 角色列表
     */
    List<Role> findAll();
    
    /**
     * 为用户分配角色
     * @param userId 用户ID
     * @param roleId 角色ID
     * @return 影响的行数
     */
    int assignRoleToUser(Integer userId, Integer roleId);
    
    /**
     * 删除用户的某个角色
     * @param userId 用户ID
     * @param roleId 角色ID
     * @return 影响的行数
     */
    int removeRoleFromUser(Integer userId, Integer roleId);
}
