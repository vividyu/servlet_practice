package com.example.resource.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

/**
 * JDBC 工具类
 * 提供数据库连接和资源关闭功能
 */
public class JdbcUtil {
    private static String url;
    private static String user;
    private static String password;
    private static String driver;

    // 静态代码块：加载数据库配置
    static {
        try {
            Properties props = new Properties();
            InputStream in = JdbcUtil.class.getClassLoader().getResourceAsStream("db.properties");
            if (in != null) {
                props.load(in);
                url = props.getProperty("jdbc.url");
                user = props.getProperty("jdbc.username");
                password = props.getProperty("jdbc.password");
                driver = props.getProperty("jdbc.driver");
            } else {
                // 默认配置（如果没有配置文件）
                url = "jdbc:mysql://localhost:3306/campus_resource?useSSL=false&characterEncoding=utf8&serverTimezone=Asia/Shanghai";
                user = "root";
                password = "root";
                driver = "com.mysql.cj.jdbc.Driver";
            }
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("数据库驱动加载失败", e);
        } catch (IOException e) {
            throw new RuntimeException("数据库配置文件加载失败", e);
        }
    }

    /**
     * 获取数据库连接
     * @return Connection 数据库连接对象
     * @throws SQLException
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * 关闭数据库资源
     * @param conn 数据库连接
     * @param st 语句对象
     * @param rs 结果集
     */
    public static void close(Connection conn, Statement st, ResultSet rs) {
        try {
            if (rs != null) rs.close();
        } catch (SQLException ignored) {}
        try {
            if (st != null) st.close();
        } catch (SQLException ignored) {}
        try {
            if (conn != null) conn.close();
        } catch (SQLException ignored) {}
    }

    /**
     * 关闭数据库连接和语句对象（无结果集）
     * @param conn 数据库连接
     * @param st 语句对象
     */
    public static void close(Connection conn, Statement st) {
        close(conn, st, null);
    }
}
