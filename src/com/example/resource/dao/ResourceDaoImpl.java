package com.example.resource.dao;

import com.example.resource.model.Resource;
import com.example.resource.util.JdbcUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 资源数据访问实现类
 */
public class ResourceDaoImpl implements ResourceDao {

    @Override
    public Resource findById(Integer id) {
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            conn = JdbcUtil.getConnection();
            String sql = "SELECT r.*, u1.name AS created_by_name, u2.name AS updated_by_name " +
                        "FROM resources r " +
                        "LEFT JOIN users u1 ON r.created_by = u1.id " +
                        "LEFT JOIN users u2 ON r.updated_by = u2.id " +
                        "WHERE r.id = ?";
            pst = conn.prepareStatement(sql);
            pst.setInt(1, id);
            rs = pst.executeQuery();
            if (rs.next()) {
                return extractResource(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            JdbcUtil.close(conn, pst, rs);
        }
        return null;
    }

    @Override
    public Resource findByResourceCode(String resourceCode) {
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            conn = JdbcUtil.getConnection();
            String sql = "SELECT r.*, u1.name AS created_by_name, u2.name AS updated_by_name " +
                        "FROM resources r " +
                        "LEFT JOIN users u1 ON r.created_by = u1.id " +
                        "LEFT JOIN users u2 ON r.updated_by = u2.id " +
                        "WHERE r.resource_code = ?";
            pst = conn.prepareStatement(sql);
            pst.setString(1, resourceCode);
            rs = pst.executeQuery();
            if (rs.next()) {
                return extractResource(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            JdbcUtil.close(conn, pst, rs);
        }
        return null;
    }

    @Override
    public List<Resource> findByPage(int offset, int limit) {
        List<Resource> resources = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            conn = JdbcUtil.getConnection();
            String sql = "SELECT r.*, u1.name AS created_by_name, u2.name AS updated_by_name " +
                        "FROM resources r " +
                        "LEFT JOIN users u1 ON r.created_by = u1.id " +
                        "LEFT JOIN users u2 ON r.updated_by = u2.id " +
                        "WHERE r.status = '正常' " +
                        "ORDER BY r.id DESC LIMIT ? OFFSET ?";
            pst = conn.prepareStatement(sql);
            pst.setInt(1, limit);
            pst.setInt(2, offset);
            rs = pst.executeQuery();
            while (rs.next()) {
                resources.add(extractResource(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            JdbcUtil.close(conn, pst, rs);
        }
        return resources;
    }

    @Override
    public List<Resource> findByConditions(String resourceName, String category, 
                                          Date startTime, Date endTime, int offset, int limit) {
        List<Resource> resources = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            conn = JdbcUtil.getConnection();
            StringBuilder sql = new StringBuilder(
                "SELECT r.*, u1.name AS created_by_name, u2.name AS updated_by_name " +
                "FROM resources r " +
                "LEFT JOIN users u1 ON r.created_by = u1.id " +
                "LEFT JOIN users u2 ON r.updated_by = u2.id " +
                "WHERE r.status = '正常'");
            
            List<Object> params = new ArrayList<>();
            
            if (resourceName != null && !resourceName.isEmpty()) {
                sql.append(" AND r.resource_name LIKE ?");
                params.add("%" + resourceName + "%");
            }
            if (category != null && !category.isEmpty()) {
                sql.append(" AND r.category = ?");
                params.add(category);
            }
            if (startTime != null) {
                sql.append(" AND r.upload_time >= ?");
                params.add(new Timestamp(startTime.getTime()));
            }
            if (endTime != null) {
                sql.append(" AND r.upload_time <= ?");
                params.add(new Timestamp(endTime.getTime()));
            }
            
            sql.append(" ORDER BY r.id DESC LIMIT ? OFFSET ?");
            params.add(limit);
            params.add(offset);
            
            pst = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                pst.setObject(i + 1, params.get(i));
            }
            
            rs = pst.executeQuery();
            while (rs.next()) {
                resources.add(extractResource(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            JdbcUtil.close(conn, pst, rs);
        }
        return resources;
    }

    @Override
    public int count() {
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            conn = JdbcUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM resources WHERE status = '正常'";
            pst = conn.prepareStatement(sql);
            rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            JdbcUtil.close(conn, pst, rs);
        }
        return 0;
    }

    @Override
    public int countByConditions(String resourceName, String category, Date startTime, Date endTime) {
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            conn = JdbcUtil.getConnection();
            StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM resources WHERE status = '正常'");
            List<Object> params = new ArrayList<>();
            
            if (resourceName != null && !resourceName.isEmpty()) {
                sql.append(" AND resource_name LIKE ?");
                params.add("%" + resourceName + "%");
            }
            if (category != null && !category.isEmpty()) {
                sql.append(" AND category = ?");
                params.add(category);
            }
            if (startTime != null) {
                sql.append(" AND upload_time >= ?");
                params.add(new Timestamp(startTime.getTime()));
            }
            if (endTime != null) {
                sql.append(" AND upload_time <= ?");
                params.add(new Timestamp(endTime.getTime()));
            }
            
            pst = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                pst.setObject(i + 1, params.get(i));
            }
            
            rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            JdbcUtil.close(conn, pst, rs);
        }
        return 0;
    }

    @Override
    public int insert(Resource resource) {
        Connection conn = null;
        PreparedStatement pst = null;
        try {
            conn = JdbcUtil.getConnection();
            String sql = "INSERT INTO resources(resource_code, resource_name, category, " +
                        "attachment_path, status, created_by, updated_by) " +
                        "VALUES(?, ?, ?, ?, ?, ?, ?)";
            pst = conn.prepareStatement(sql);
            pst.setString(1, resource.getResourceCode());
            pst.setString(2, resource.getResourceName());
            pst.setString(3, resource.getCategory());
            pst.setString(4, resource.getAttachmentPath());
            pst.setString(5, resource.getStatus() != null ? resource.getStatus() : "正常");
            pst.setObject(6, resource.getCreatedBy());
            pst.setObject(7, resource.getUpdatedBy());
            return pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            JdbcUtil.close(conn, pst);
        }
        return 0;
    }

    @Override
    public int update(Resource resource) {
        Connection conn = null;
        PreparedStatement pst = null;
        try {
            conn = JdbcUtil.getConnection();
            String sql = "UPDATE resources SET resource_name = ?, category = ?, " +
                        "attachment_path = ?, status = ?, updated_by = ? WHERE id = ?";
            pst = conn.prepareStatement(sql);
            pst.setString(1, resource.getResourceName());
            pst.setString(2, resource.getCategory());
            pst.setString(3, resource.getAttachmentPath());
            pst.setString(4, resource.getStatus());
            pst.setObject(5, resource.getUpdatedBy());
            pst.setInt(6, resource.getId());
            return pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            JdbcUtil.close(conn, pst);
        }
        return 0;
    }

    @Override
    public int delete(Integer id) {
        Connection conn = null;
        PreparedStatement pst = null;
        try {
            conn = JdbcUtil.getConnection();
            // 软删除：将状态改为"已删除"
            String sql = "UPDATE resources SET status = '已删除' WHERE id = ?";
            pst = conn.prepareStatement(sql);
            pst.setInt(1, id);
            return pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            JdbcUtil.close(conn, pst);
        }
        return 0;
    }

    @Override
    public int batchInsert(List<Resource> resources) {
        Connection conn = null;
        PreparedStatement pst = null;
        int successCount = 0;
        try {
            conn = JdbcUtil.getConnection();
            conn.setAutoCommit(false);
            String sql = "INSERT INTO resources(resource_code, resource_name, category, " +
                        "attachment_path, status, created_by, updated_by) " +
                        "VALUES(?, ?, ?, ?, ?, ?, ?)";
            pst = conn.prepareStatement(sql);
            
            for (Resource resource : resources) {
                pst.setString(1, resource.getResourceCode());
                pst.setString(2, resource.getResourceName());
                pst.setString(3, resource.getCategory());
                pst.setString(4, resource.getAttachmentPath());
                pst.setString(5, resource.getStatus() != null ? resource.getStatus() : "正常");
                pst.setObject(6, resource.getCreatedBy());
                pst.setObject(7, resource.getUpdatedBy());
                pst.addBatch();
            }
            
            int[] results = pst.executeBatch();
            conn.commit();
            
            for (int result : results) {
                if (result > 0) {
                    successCount++;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            JdbcUtil.close(conn, pst);
        }
        return successCount;
    }

    /**
     * 从 ResultSet 提取资源对象
     * @param rs 结果集
     * @return Resource 资源对象
     * @throws SQLException
     */
    private Resource extractResource(ResultSet rs) throws SQLException {
        Resource resource = new Resource();
        resource.setId(rs.getInt("id"));
        resource.setResourceCode(rs.getString("resource_code"));
        resource.setResourceName(rs.getString("resource_name"));
        resource.setCategory(rs.getString("category"));
        resource.setUploadTime(rs.getTimestamp("upload_time"));
        resource.setAttachmentPath(rs.getString("attachment_path"));
        resource.setStatus(rs.getString("status"));
        
        Object createdBy = rs.getObject("created_by");
        resource.setCreatedBy(createdBy != null ? (Integer) createdBy : null);
        
        Object updatedBy = rs.getObject("updated_by");
        resource.setUpdatedBy(updatedBy != null ? (Integer) updatedBy : null);
        
        resource.setCreatedAt(rs.getTimestamp("created_at"));
        resource.setUpdatedAt(rs.getTimestamp("updated_at"));
        
        // 关联字段
        resource.setCreatedByName(rs.getString("created_by_name"));
        resource.setUpdatedByName(rs.getString("updated_by_name"));
        
        return resource;
    }
}
