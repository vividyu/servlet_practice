# 校园数字资源管理系统

## 项目简介

这是一个基于 **Java Servlet + Thymeleaf + MySQL** 的校园数字资源管理系统，适用于高职院校的 Web 开发教学实践。

项目采用传统的 MVC 架构，不使用 Spring Boot 等高级框架，便于学生理解 Web 开发的底层原理。

## 技术栈

- **后端**：Java Servlet 4.0
- **前端模板**：Thymeleaf 3.0
- **数据库**：MySQL 8.0
- **构建工具**：Maven 3.x
- **服务器**：Tomcat 9.0+
- **Excel 处理**：Apache POI 5.2
- **开发工具**：IDEA / Eclipse

## 功能模块

### 1. 登录模块
- 用户登录（管理员/普通用户）
- 会话管理
- 登录状态验证
- 密码 MD5 加密

### 2. 个人信息管理
- 查看个人信息
- 修改基本信息（姓名、邮箱、电话）
- 修改密码（需验证旧密码）

### 3. 资源目录管理
- 资源列表展示（支持分页）
- 多条件查询（资源名称、类别、时间范围）
- 新增资源（管理员）
- 修改资源（管理员）
- 删除资源（管理员，软删除）
- 文件上传与下载
- Excel 批量导入（管理员）
- Excel 数据导出

### 4. 权限控制
- 两种角色：管理员（ROLE_ADMIN）、普通用户（ROLE_USER）
- Filter 过滤器实现权限验证
- 管理员拥有全部权限
- 普通用户仅可查看和下载

## 项目结构

```
servlet_practice/
├── src/
│   ├── com/example/resource/
│   │   ├── dao/                  # 数据访问层
│   │   │   ├── UserDao.java
│   │   │   ├── UserDaoImpl.java
│   │   │   ├── RoleDao.java
│   │   │   ├── RoleDaoImpl.java
│   │   │   ├── ResourceDao.java
│   │   │   └── ResourceDaoImpl.java
│   │   ├── filter/               # 过滤器
│   │   │   ├── AuthFilter.java
│   │   │   └── EncodingFilter.java
│   │   ├── model/                # 实体类
│   │   │   ├── User.java
│   │   │   ├── Role.java
│   │   │   └── Resource.java
│   │   ├── servlet/              # Servlet 控制器
│   │   │   ├── LoginServlet.java
│   │   │   ├── LogoutServlet.java
│   │   │   ├── ProfileServlet.java
│   │   │   ├── ResourceListServlet.java
│   │   │   ├── ResourceEditServlet.java
│   │   │   ├── ResourceImportServlet.java
│   │   │   └── FileDownloadServlet.java
│   │   └── util/                 # 工具类
│   │       ├── JdbcUtil.java
│   │       ├── ExcelUtil.java
│   │       ├── FileUtil.java
│   │       ├── SessionUtil.java
│   │       └── MD5Util.java
│   └── db.properties             # 数据库配置
├── webapp/
│   ├── WEB-INF/
│   │   ├── views/                # Thymeleaf 模板
│   │   │   ├── login.html
│   │   │   ├── profile.html
│   │   │   ├── resource_list.html
│   │   │   ├── resource_edit.html
│   │   │   └── no_permission.html
│   │   └── web.xml               # Web 应用配置
│   └── static/                   # 静态资源
│       ├── css/
│       │   └── style.css
│       └── js/
│           └── common.js
├── uploads/                      # 文件上传目录
├── database.sql                  # 数据库脚本
├── pom.xml                       # Maven 配置
└── README.md                     # 项目文档
```

## 环境准备

### 1. 安装 JDK
- 版本：JDK 8 或更高版本
- 配置环境变量 `JAVA_HOME`

### 2. 安装 MySQL
- 版本：MySQL 8.0 或更高版本
- 创建数据库并执行 `database.sql` 脚本

### 3. 安装 Maven
- 版本：Maven 3.6 或更高版本
- 配置环境变量 `MAVEN_HOME`

### 4. 安装 Tomcat
- 版本：Tomcat 9.0 或更高版本
- 配置 Tomcat 服务器

## 部署步骤

### 1. 创建数据库

```bash
# 登录 MySQL
mysql -u root -p

# 执行数据库脚本
source /path/to/database.sql
```

或者使用 MySQL 客户端工具（Navicat、DBeaver 等）导入 `database.sql` 文件。

### 2. 配置数据库连接

编辑 `src/db.properties` 文件，修改数据库连接信息：

```properties
jdbc.url=jdbc:mysql://localhost:3306/campus_resource?useSSL=false&characterEncoding=utf8&serverTimezone=Asia/Shanghai
jdbc.username=root
jdbc.password=your_password
```

### 3. 编译项目

```bash
# 进入项目目录
cd servlet_practice

# 使用 Maven 编译打包
mvn clean package
```

编译成功后，在 `target` 目录下会生成 `servlet_practice.war` 文件。

### 4. 部署到 Tomcat

#### 方法一：手动部署
1. 将 `servlet_practice.war` 复制到 Tomcat 的 `webapps` 目录
2. 启动 Tomcat 服务器
3. 访问 `http://localhost:8080/servlet_practice`

#### 方法二：使用 Maven Tomcat 插件
```bash
# 直接运行（不需要安装 Tomcat）
mvn tomcat7:run
```

访问 `http://localhost:8080/servlet_practice`

### 5. 登录系统

使用以下测试账号登录：

**管理员账号：**
- 用户名：`admin`
- 密码：`admin123`

**普通用户账号：**
- 用户名：`user1`
- 密码：`user123`

## 主要功能演示

### 管理员功能
1. 登录系统
2. 查看资源列表
3. 新增资源（可上传附件）
4. 修改资源信息
5. 删除资源
6. 批量导入 Excel
7. 导出 Excel
8. 修改个人信息
9. 修改密码

### 普通用户功能
1. 登录系统
2. 查看资源列表
3. 下载资源附件
4. 导出 Excel
5. 修改个人信息
6. 修改密码

## Excel 导入格式

导入 Excel 文件时，请按以下格式准备数据（第一行为表头）：

| 资源编号 | 资源名称 | 类别 |
|---------|---------|------|
| RES001  | Java教程 | 文档 |
| RES002  | MySQL视频 | 视频 |
| RES003  | 项目源码 | 代码 |

## 注意事项

1. **数据库编码**：确保数据库使用 `utf8mb4` 编码，支持中文和特殊字符
2. **文件上传**：`uploads` 目录需要有写权限
3. **密码加密**：系统使用 MD5 加密存储密码（教学用，生产环境建议使用更安全的加密方式）
4. **会话超时**：默认 30 分钟，可在 `web.xml` 中修改
5. **Tomcat 配置**：如果文件上传较大，需要修改 Tomcat 的 `maxPostSize` 配置

## 学习建议

1. **理解 MVC 架构**：DAO 层负责数据访问，Servlet 层负责业务逻辑，View 层负责展示
2. **掌握 Servlet 生命周期**：`init()`、`service()`、`destroy()`
3. **学习过滤器（Filter）**：实现权限控制、字符编码等横切关注点
4. **熟悉 JDBC 操作**：连接管理、PreparedStatement、事务处理
5. **练习文件操作**：文件上传、下载、Excel 解析

## 扩展练习

1. 添加"类别管理"模块，管理资源类别
2. 实现资源的多级分类
3. 添加资源评论功能
4. 实现资源浏览次数统计
5. 添加用户管理功能（管理员可管理用户）
6. 实现日志记录功能
7. 优化界面样式（使用 Bootstrap）
8. 添加数据校验和异常处理

## 常见问题

### Q1：数据库连接失败
- 检查 MySQL 服务是否启动
- 确认数据库名、用户名、密码是否正确
- 检查 MySQL 驱动版本是否匹配

### Q2：中文乱码
- 确保数据库使用 `utf8mb4` 编码
- 检查 Tomcat 的 `server.xml` 配置 `URIEncoding="UTF-8"`
- 确认 JSP/HTML 页面声明了 `charset=UTF-8`

### Q3：文件上传失败
- 检查 `uploads` 目录是否存在且有写权限
- 确认 Servlet 使用了 `@MultipartConfig` 注解
- 检查文件大小是否超过限制

### Q4：登录后跳转 404
- 确认 Servlet 的 URL 映射配置正确
- 检查项目的 Context Path 是否为 `/servlet_practice`

## 作者

教学示例项目 - 适用于高职 Web 开发课程

## 许可

本项目仅用于教学目的，可自由使用和修改。
