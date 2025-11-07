# 📘《校园数字资源管理系统》

## 第 5 章  资源目录管理（CRUD + 分页 + 查询） 实训指导书

---

## 一、实训目的

1. **掌握** Servlet + JDBC 实现列表查询、分页、模糊搜索。
2. **能够** 完成新增、修改、删除完整 CRUD 业务流程。
3. **熟悉** Thymeleaf 页面动态渲染数据列表及表单回显。
4. **理解** 分页 SQL（LIMIT / OFFSET）实现原理。
5. **掌握** 使用 PreparedStatement 预编译防止 SQL 注入。

---

## 二、实训环境

### 1. 硬件环境

* 8GB 内存、10GB 以上可用磁盘空间

### 2. 软件环境

| 软件     | 版本        |
| ------ | --------- |
| JDK    | 1.8 / 11  |
| IDEA   | 2021+     |
| Tomcat | 9 / 10    |
| MySQL  | 5.7 / 8.0 |

---

## 三、背景知识（原理讲解）

### 1. 资源目录数据表（resources）

| 字段            | 类型       | 约束       | 说明   |
| ------------- | -------- | -------- | ---- |
| id            | INT      | PK, 自增   | 主键   |
| resource_code | VARCHAR  | UNIQUE   | 资源编号 |
| resource_name | VARCHAR  | NOT NULL | 资源名称 |
| category      | VARCHAR  | -        | 资源分类 |
| upload_time   | DATETIME | 默认现在     | 上传时间 |
| status        | VARCHAR  | -        | 状态   |

---

### 2. 分页 SQL 原理

```sql
SELECT * FROM resources
WHERE resource_name LIKE ?
ORDER BY upload_time DESC
LIMIT ? OFFSET ?;
```

参数说明：

| 参数     | 说明                  |
| ------ | ------------------- |
| LIKE   | 模糊查询关键字             |
| LIMIT  | 每页数据条数              |
| OFFSET | 起始偏移量：(page-1)*size |

---

### 3. 交互流程

```
列表请求 → 读取 page、keyword → SQL 查询数据 → 回传 Thymeleaf 渲染 → 显示分页
```

---

### 4. 常见错误

| 错误       | 解决                           |
| -------- | ---------------------------- |
| 查询字段为空报错 | LIKE 关键字加 `%%` 保护            |
| 删除后列表不刷新 | redirect 代替 forward          |
| 中文查询失败   | 连接加 `characterEncoding=utf8` |

---

## 四、实训任务

| 任务 | 内容               |
| -- | ---------------- |
| 基础 | 资源列表分页展示 + 关键字搜索 |
| 进阶 | 新增、修改、删除         |
| 拓展 | 状态字段下拉、分类筛选      |

---

## 五、实训步骤

---

### ✅ 步骤 1：创建列表页面 `resource_list.html`

```html
<form action="/resource" method="get">
  关键字：<input type="text" name="kw" th:value="${kw}">
  <button>查询</button>
  <a href="/resource/add">新增资源</a>
</form>

<table border="1">
  <tr>
    <th>ID</th><th>编号</th><th>名称</th><th>分类</th><th>操作</th>
  </tr>
  <tr th:each="r : ${list}">
    <td th:text="${r.id}"></td>
    <td th:text="${r.resourceCode}"></td>
    <td th:text="${r.resourceName}"></td>
    <td th:text="${r.category}"></td>
    <td>
      <a th:href="@{'/resource/edit?id='+${r.id}}">修改</a>
      <a th:href="@{'/resource/delete?id='+${r.id}}" onclick="return confirm('确认删除?')">删除</a>
    </td>
  </tr>
</table>

<div>
  当前页：<span th:text="${page}"></span>
  <a th:href="@{'/resource?page='+${page-1}+'&kw='+${kw}}" th:if="${page>1}">上一页</a>
  <a th:href="@{'/resource?page='+${page+1}+'&kw='+${kw}}">下一页</a>
</div>
```

<此处截图>

---

### ✅ 步骤 2：编写 ResourceServlet 处理分页 + 搜索

```java
@WebServlet("/resource")
public class ResourceServlet extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String kw = req.getParameter("kw") == null ? "" : req.getParameter("kw");
        int page = req.getParameter("page") == null ? 1 : Integer.parseInt(req.getParameter("page"));
        int size = 5;

        int offset = (page - 1) * size;
        List<Resource> list = new ArrayList<>();

        try(Connection conn = JdbcUtil.getConnection()) {
            String sql = "SELECT * FROM resources WHERE resource_name LIKE ? ORDER BY id DESC LIMIT ? OFFSET ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + kw + "%");
            ps.setInt(2, size);
            ps.setInt(3, offset);

            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                list.add(new Resource(rs.getInt("id"), rs.getString("resource_code"),
                        rs.getString("resource_name"), rs.getString("category")));
            }
        }

        req.setAttribute("list", list);
        req.setAttribute("kw", kw);
        req.setAttribute("page", page);
        req.getRequestDispatcher("/templates/resource_list.html").forward(req, resp);
    }
}
```

<此处截图>

---

### ✅ 步骤 3：新增资源页面 `resource_edit.html`

```html
<form action="/resource/save" method="post">
  编号: <input name="resource_code"><br/>
  名称: <input name="resource_name"><br/>
  分类: <input name="category"><br/>
  <button>提交</button>
</form>
```

---

### ✅ 步骤 4：新增 & 修改 & 删除 Servlet

```java
@WebServlet("/resource/save")
public class ResourceSaveServlet extends HttpServlet {
  protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
      String code=req.getParameter("resource_code");
      String name=req.getParameter("resource_name");
      String cat=req.getParameter("category");

      try(Connection conn=JdbcUtil.getConnection()){
          String sql="INSERT INTO resources(resource_code,resource_name,category) VALUES(?,?,?)";
          PreparedStatement ps=conn.prepareStatement(sql);
          ps.setString(1,code);
          ps.setString(2,name);
          ps.setString(3,cat);
          ps.executeUpdate();
      }
      resp.sendRedirect("/resource");
  }
}

@WebServlet("/resource/delete")
public class ResourceDeleteServlet extends HttpServlet {
  protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
      try(Connection conn=JdbcUtil.getConnection()){
          PreparedStatement ps=conn.prepareStatement("DELETE FROM resources WHERE id=?");
          ps.setInt(1, Integer.parseInt(req.getParameter("id")));
          ps.executeUpdate();
      }
      resp.sendRedirect("/resource");
  }
}
```

<此处截图>

---

### ✅ 步骤 5：测试验收

| 测试项          | 预期      |
| ------------ | ------- |
| 访问 /resource | 出现分页列表  |
| 搜索关键字        | 结果过滤    |
| 点击删除         | 删除并刷新   |
| 新增资源         | 写入数据库展示 |

<此处截图>

---

## 六、实训注意事项

1. **查询必须携带 `%keyword%` 防止空查报错**
2. **删除必须 redirect，否则页面不会刷新**
3. **禁止字符串拼接 SQL**

---

## 七、提交要求

文件命名：

```
学号_姓名_第5章资源CRUD.zip
```

需包含：

* 列表分页截图
* 搜索结果截图
* 新增成功截图
* 删除确认截图

---

## 八、扩展（思考）题

1. 如何实现带总页码分页？
2. 如何支持多字段组合搜索？
3. 删除改为逻辑删除应如何设计？
4. 如何记录操作日志（日审计）？
5. 如何加入批量删除功能？
