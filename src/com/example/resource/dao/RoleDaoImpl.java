package com.example.resource.dao;

import com.example.resource.model.Role;
import com.example.resource.util.JdbcUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 角色数据访问实现类
 */
public class RoleDaoImpl implements RoleDao {

    @Override
    public Set<Role> findRolesByUserId(Integer userId) {
        Set<Role> roles = new HashSet<>();
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            conn = JdbcUtil.getConnection();
            String sql = "SELECT r.* FROM roles r " +
                        "INNER JOIN user_roles ur ON r.id = ur.role_id " +
                        "WHERE ur.user_id = ?";
            pst = conn.prepareStatement(sql);
            pst.setInt(1, userId);
            rs = pst.executeQuery();
            while (rs.next()) {
                roles.add(extractRole(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            JdbcUtil.close(conn, pst, rs);
        }
        return roles;
    }

    @Override
    public Role findById(Integer id) {
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            conn = JdbcUtil.getConnection();
            String sql = "SELECT * FROM roles WHERE id = ?";
            pst = conn.prepareStatement(sql);
            pst.setInt(1, id);
            rs = pst.executeQuery();
            if (rs.next()) {
                return extractRole(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            JdbcUtil.close(conn, pst, rs);
        }
        return null;
    }

    @Override
    public Role findByRoleName(String roleName) {
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            conn = JdbcUtil.getConnection();
            String sql = "SELECT * FROM roles WHERE role_name = ?";
            pst = conn.prepareStatement(sql);
            pst.setString(1, roleName);
            rs = pst.executeQuery();
            if (rs.next()) {
                return extractRole(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            JdbcUtil.close(conn, pst, rs);
        }
        return null;
    }

    @Override
    public List<Role> findAll() {
        List<Role> roles = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            conn = JdbcUtil.getConnection();
            String sql = "SELECT * FROM roles ORDER BY id";
            pst = conn.prepareStatement(sql);
            rs = pst.executeQuery();
            while (rs.next()) {
                roles.add(extractRole(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            JdbcUtil.close(conn, pst, rs);
        }
        return roles;
    }

    @Override
    public int assignRoleToUser(Integer userId, Integer roleId) {
        Connection conn = null;
        PreparedStatement pst = null;
        try {
            conn = JdbcUtil.getConnection();
            String sql = "INSERT INTO user_roles(user_id, role_id) VALUES(?, ?)";
            pst = conn.prepareStatement(sql);
            pst.setInt(1, userId);
            pst.setInt(2, roleId);
            return pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            JdbcUtil.close(conn, pst);
        }
        return 0;
    }

    @Override
    public int removeRoleFromUser(Integer userId, Integer roleId) {
        Connection conn = null;
        PreparedStatement pst = null;
        try {
            conn = JdbcUtil.getConnection();
            String sql = "DELETE FROM user_roles WHERE user_id = ? AND role_id = ?";
            pst = conn.prepareStatement(sql);
            pst.setInt(1, userId);
            pst.setInt(2, roleId);
            return pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            JdbcUtil.close(conn, pst);
        }
        return 0;
    }

    /**
     * 从 ResultSet 提取角色对象
     * @param rs 结果集
     * @return Role 角色对象
     * @throws SQLException
     */
    private Role extractRole(ResultSet rs) throws SQLException {
        Role role = new Role();
        role.setId(rs.getInt("id"));
        role.setRoleName(rs.getString("role_name"));
        return role;
    }
}
