
项目主题：校园数字资源管理系统  
技术栈：Java Servlet + Thymeleaf 模板 + MySQL 数据库  
教学目标：代码结构清晰、功能基础、适合高职学生理解与练习  

### 一、功能要求  
1. 登录模块：  
   - 用户（管理员、普通用户）通过用户名／密码登录。  
   - 登录后跳转后台首页。  
   - 会话管理：用户登录状态维持、会话超时自动注销。  
   - 未登录访问后台受保护资源时，重定向至登录页。  

2. 个人信息管理模块：  
   - 登录用户可查看／修改自己的基本信息：姓名、邮箱、电话、密码。  
   - 修改密码时需输入旧密码确认。  
   - 修改成功后提示用户，并可能要求重新登录。  

3. 表单处理模块（以“资源目录”为例）：  
   - 在左侧导航栏提供菜单项“资源目录管理”。  
   - 右侧区域显示资源列表页面。  
     * 支持分页（例如每页 10 条／20 条记录）。  
     * 支持查询（例如按资源名称、编号、类别、上传时间区间等）。  
   - 顶部按钮：新增、导入Excel、导出Excel。  
   - 列表每行末尾按钮：修改、删除、下载（如果有附件）。  
     * 管理员用户可见“新增”“修改”“删除”按钮。  
     * 普通用户只可见“下载”按钮／导出按钮，不可新增／修改／删除。  
   - 新增／修改页面采用 Thymeleaf 模板表单提交给对应 Servlet。  
   - 删除操作提示确认对话框，再调用 Servlet 完成删除。  
   - 导出按钮：将当前查询／分页结果导出为 Excel 文件供用户下载。  
   - 上传附件字段：资源记录可包括文件附件（例如 PDF、图片、压缩包），用户可点击“下载”按钮下载。  

4. Excel 表格导入模块：  
   - 在资源管理页面提供“批量导入”按钮。  
   - 用户上传一个 Excel 文件（以 .xlsx 为例）。  
   - 后台 Servlet 解析该 Excel（建议使用 Apache POI）。  
   - 将解析后的数据插入数据库；记录“成功插入条数”“失败条数”“失败原因（行号、错误内容）”。  
   - 导入完成后跳回列表页面，并显示导入结果提示。  

5. 文件下载模块：  
   - 资源记录中的“附件”字段存储文件路径／文件名。  
   - 点击下载按钮后由 Servlet 读取文件流，设置 MIME 类型与响应头，让浏览器下载。  
   - 管理员可删除或替换附件。若无附件显示“无附件”／不可下载。  

6. 权限控制模块：  
   - 两个角色：管理员 (ROLE_ADMIN)、普通用户 (ROLE_USER)。  
   - 管理员：可访问所有模块，拥有新增／修改／删除／导入／导出权限。  
   - 普通用户：仅查看列表、下载、导出，不可新增／修改／删除／导入。  
   - 每个 Servlet 入口或 Filter 中检查用户登录状态与角色；若无权限，跳转 “无权限”页面。  
   - 页面模板中根据当前用户角色隐藏／禁用操作按钮（如普通用户界面看不到新增／删除按钮）。  

### 二、数据库脚本（MySQL）  
```sql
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
  status VARCHAR(50),               -- 示例：‘正常’、‘已删除’等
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
````

### 三、代码结构建议

```
src/
└─ com.example.resource/
   ├─ servlet/
   │    LoginServlet.java
   │    LogoutServlet.java
   │    ProfileServlet.java
   │    ResourceListServlet.java
   │    ResourceEditServlet.java
   │    ResourceImportServlet.java
   │    FileDownloadServlet.java
   ├─ model/
   │    User.java
   │    Role.java
   │    Resource.java
   ├─ dao/
   │    UserDao.java, UserDaoImpl.java
   │    RoleDao.java, RoleDaoImpl.java
   │    ResourceDao.java, ResourceDaoImpl.java
   ├─ util/
   │    JdbcUtil.java
   │    ExcelUtil.java
   │    FileUtil.java
   │    SessionUtil.java
webapp/
└─ WEB-INF/
     views/
        login.html
        profile.html
        resource_list.html
        resource_edit.html
        no_permission.html
└─ static/
     css/
     js/
     images/
web.xml
```

### 四、关键代码片段（示例）

#### JdbcUtil.java

```java
public class JdbcUtil {
    private static String url = "jdbc:mysql://localhost:3306/campus_resource?useSSL=false&characterEncoding=utf8";
    private static String user = "your_db_user";
    private static String password = "your_db_password";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public static void close(Connection conn, Statement st, ResultSet rs) {
        try { if (rs != null) rs.close(); } catch (SQLException ignored) {}
        try { if (st != null) st.close(); } catch (SQLException ignored) {}
        try { if (conn != null) conn.close(); } catch (SQLException ignored) {}
    }
}
```

#### LoginServlet.java（简化）

```java
@WebServlet("/login")
public class LoginServlet extends HttpServlet {
  protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    String username = request.getParameter("username");
    String password = request.getParameter("password");
    // 教学中可使用 MD5(password) 比对
    User user = userDao.findByUsernameAndPassword(username, DigestUtil.md5(password));
    if (user != null) {
      request.getSession().setAttribute("currentUser", user);
      response.sendRedirect(request.getContextPath() + "/resourceList");
    } else {
      request.setAttribute("error", "用户名或密码错误");
      request.getRequestDispatcher("/WEB-INF/views/login.html").forward(request, response);
    }
  }
}
```

#### Thymeleaf 模板 login.html（片段）

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head><title>登录</title></head>
<body>
  <form th:action="@{/login}" method="post">
    <label>用户名：<input type="text" name="username"/></label><br/>
    <label>密码：<input type="password" name="password"/></label><br/>
    <button type="submit">登录</button>
    <p th:if="${error}" th:text="${error}"></p>
  </form>
</body>
</html>
```

### 五、教学提示

* 强调 Servlet + JDBC + 模板（Thymeleaf）是传统 Web 开发基础。
* 避免使用 Spring Boot、Spring MVC、JPA 等高级框架，以便学生理解底层原理。
* 代码需注释清晰、逻辑易读。
* Excel 导入、文件下载作为拓展练习。
* 安全基础点：密码不要明文存储（教学中可演示 MD5／SHA256）、敏感操作检查权限。
* 演示数据库脚本部署、数据初始化、界面操作流程、异常处理。
* 可安排课堂练习：例如新增一个“类别管理”模块，结构同“资源目录管理”模块。

```
