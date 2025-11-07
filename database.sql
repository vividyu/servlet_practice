-- 创建数据库（示例名 campus_resource）  
CREATE DATABASE IF NOT EXISTS campus_resource CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;  
USE campus_resource;

-- 用户表  
CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,   -- 教学用可用 MD5／SHA256 存储
  name VARCHAR(100),
  email VARCHAR(100),
  phone VARCHAR(20),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 角色表  
CREATE TABLE roles (
  id INT AUTO_INCREMENT PRIMARY KEY,
  role_name VARCHAR(50) NOT NULL UNIQUE
);

-- 用户-角色关联表（多对多）  
CREATE TABLE user_roles (
  user_id INT NOT NULL,
  role_id INT NOT NULL,
  PRIMARY KEY(user_id, role_id),
  FOREIGN KEY (user_id) REFERENCES users(id),
  FOREIGN KEY (role_id) REFERENCES roles(id)
);

-- 资源目录表  
CREATE TABLE resources (
  id INT AUTO_INCREMENT PRIMARY KEY,
  resource_code VARCHAR(50) NOT NULL UNIQUE,
  resource_name VARCHAR(200) NOT NULL,
  category VARCHAR(100),
  upload_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  attachment_path VARCHAR(500),     -- 存储附件文件路径
  status VARCHAR(50),               -- 示例：'正常'、'已删除'等
  created_by INT,                   -- 创建人用户ID
  updated_by INT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (created_by) REFERENCES users(id),
  FOREIGN KEY (updated_by) REFERENCES users(id)
);

-- 插入角色示例数据  
INSERT INTO roles(role_name) VALUES ('ROLE_ADMIN'), ('ROLE_USER');

-- 插入用户示例数据（密码可用 md5 加密教学）  
INSERT INTO users(username, password, name, email, phone) VALUES
('admin', MD5('admin123'), '管理员', 'admin@example.com', '13800000000'),
('user1', MD5('user123'), '普通用户一', 'user1@example.com', '13900000001');

-- 用户-角色关联示例  
INSERT INTO user_roles(user_id, role_id) VALUES
(1, 1),  -- admin 为 ROLE_ADMIN
(2, 2);  -- user1 为 ROLE_USER
