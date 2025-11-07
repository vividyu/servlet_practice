# 快速开始指南

## 一、环境要求

- JDK 8+
- MySQL 8.0+
- Maven 3.6+
- Tomcat 9.0+ 或使用 Maven Tomcat 插件

## 二、快速部署步骤

### 1. 创建数据库

打开 MySQL 命令行或客户端工具，执行：

```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS campus_resource CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- 使用数据库
USE campus_resource;

-- 导入数据库脚本
source d:/projects/servlet_practice/database.sql
```

或者直接在 MySQL 客户端导入 `database.sql` 文件。

### 2. 配置数据库连接

编辑 `src/db.properties` 文件，修改数据库连接信息：

```properties
jdbc.url=jdbc:mysql://localhost:3306/campus_resource?useSSL=false&characterEncoding=utf8&serverTimezone=Asia/Shanghai
jdbc.username=root
jdbc.password=你的MySQL密码
```

### 3. 编译和运行

#### 方式一：使用 Maven Tomcat 插件（推荐）

```bash
# 进入项目目录
cd d:\projects\servlet_practice

# 编译并运行
mvn clean tomcat7:run
```

访问：http://localhost:8080/servlet_practice

#### 方式二：部署到 Tomcat 服务器

```bash
# 编译打包
mvn clean package

# 将 target/servlet_practice.war 复制到 Tomcat 的 webapps 目录
# 启动 Tomcat
# 访问 http://localhost:8080/servlet_practice
```

### 4. 登录系统

**管理员账号：**
- 用户名：admin
- 密码：admin123

**普通用户账号：**
- 用户名：user1
- 密码：user123

## 三、功能测试

### 管理员测试流程

1. ✅ 使用 admin 账号登录
2. ✅ 查看资源列表
3. ✅ 点击"新增资源"，填写信息并上传文件
4. ✅ 点击"修改"按钮，修改资源信息
5. ✅ 点击"删除"按钮，删除资源
6. ✅ 点击"导入Excel"，上传 Excel 文件批量导入
7. ✅ 点击"导出Excel"，下载当前列表数据
8. ✅ 使用搜索功能查询资源
9. ✅ 点击"个人信息"，修改个人资料
10. ✅ 修改密码后重新登录

### 普通用户测试流程

1. ✅ 使用 user1 账号登录
2. ✅ 查看资源列表（看不到新增、修改、删除按钮）
3. ✅ 点击"下载"按钮下载资源附件
4. ✅ 点击"导出Excel"下载数据
5. ✅ 使用搜索功能查询资源
6. ✅ 尝试访问管理功能（应该被拦截显示无权限页面）

## 四、项目结构说明

```
servlet_practice/
├── src/                          # Java 源代码
│   ├── com/example/resource/
│   │   ├── dao/                  # 数据访问层（DAO）
│   │   ├── filter/               # 过滤器（权限控制、编码）
│   │   ├── model/                # 实体类（User、Role、Resource）
│   │   ├── servlet/              # Servlet 控制器
│   │   └── util/                 # 工具类（JDBC、Excel、File、Session）
│   └── db.properties             # 数据库配置
├── webapp/
│   ├── WEB-INF/
│   │   ├── views/                # Thymeleaf 视图模板
│   │   └── web.xml               # Web 应用配置
│   └── static/                   # 静态资源（CSS、JS）
├── uploads/                      # 文件上传目录
├── database.sql                  # 数据库脚本
├── pom.xml                       # Maven 配置
└── README.md                     # 详细文档
```

## 五、常见问题解决

### 1. 数据库连接失败

**错误信息：** `Communications link failure` 或 `Access denied`

**解决方法：**
- 确认 MySQL 服务已启动
- 检查 `db.properties` 中的用户名和密码
- 确认数据库 `campus_resource` 已创建

### 2. 中文乱码

**解决方法：**
- 确保数据库字符集为 `utf8mb4`
- 检查 Tomcat `server.xml` 配置：
  ```xml
  <Connector port="8080" URIEncoding="UTF-8" />
  ```

### 3. 找不到类或方法

**解决方法：**
```bash
# 清理并重新编译
mvn clean compile
```

### 4. 端口被占用

**错误信息：** `Address already in use`

**解决方法：**
- 修改端口号：编辑 `pom.xml` 中的 Tomcat 插件配置
  ```xml
  <configuration>
      <port>8081</port>  <!-- 改为其他端口 -->
  </configuration>
  ```

### 5. 文件上传失败

**解决方法：**
- 确保 `uploads` 目录存在
- 检查目录权限
- Windows 下可能需要使用绝对路径

## 六、Excel 导入测试

### 准备测试数据

创建一个 Excel 文件（`test_import.xlsx`），内容如下：

| 资源编号 | 资源名称 | 类别 |
|---------|---------|------|
| RES001  | Java教程 | 文档 |
| RES002  | MySQL视频 | 视频 |
| RES003  | 项目源码 | 代码 |

### 导入步骤

1. 登录管理员账号
2. 进入资源列表页面
3. 点击"导入Excel"按钮
4. 选择准备好的 Excel 文件
5. 系统自动解析并导入
6. 查看导入结果提示

## 七、开发调试

### IDEA 配置

1. 打开项目：`File -> Open -> 选择项目目录`
2. Maven 自动导入依赖
3. 配置 Tomcat：`Run -> Edit Configurations -> Add Tomcat Server`
4. 设置 Deployment：添加 `Artifact -> servlet_practice:war exploded`
5. 启动调试

### Eclipse 配置

1. 导入项目：`File -> Import -> Existing Maven Projects`
2. 配置服务器：`Window -> Preferences -> Server -> Runtime Environments`
3. 添加 Tomcat 服务器
4. 右键项目：`Run As -> Run on Server`

## 八、技术要点

### MVC 架构
- **Model（模型）**：`model` 包中的实体类
- **View（视图）**：`webapp/WEB-INF/views` 中的 HTML 模板
- **Controller（控制器）**：`servlet` 包中的 Servlet 类

### 数据流程
1. 用户请求 → Filter 过滤器（权限验证）
2. → Servlet 控制器（处理业务逻辑）
3. → DAO 层（数据库操作）
4. → 返回结果 → Thymeleaf 模板渲染
5. → 响应给用户

### 安全机制
- 密码 MD5 加密存储
- Filter 实现登录验证
- 基于角色的权限控制（RBAC）
- SQL 防注入（使用 PreparedStatement）

## 九、学习路径

1. **第一周**：理解项目结构，运行项目，测试各功能
2. **第二周**：学习 Servlet 和 Filter 的工作原理
3. **第三周**：研究 DAO 层和 JDBC 操作
4. **第四周**：学习 Thymeleaf 模板引擎
5. **第五周**：实现扩展功能（用户管理、日志记录等）

## 十、技术支持

如遇到问题，可以：
1. 查看 `README.md` 详细文档
2. 检查代码注释
3. 查看控制台错误日志
4. 参考 Java Servlet、MySQL、Thymeleaf 官方文档

---

**祝学习顺利！** 🎉
