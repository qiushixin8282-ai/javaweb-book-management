# 图书信息管理系统（Book Management System）

Java Web 项目实践期末大作业。技术栈：Spring Boot 3.5 + Spring MVC + Thymeleaf + Spring Data JPA + MySQL 8。

## 功能清单

- 图书列表分页展示（每页 6 条，Pageable 分页）
- 按书名 / 作者模糊搜索，按分类筛选，支持按价格、库存、书名排序
- 列表页统计卡片：图书种类、库存总量、缺货种类、图书分类（JPA 聚合查询）
- 新增图书：表单校验（书名、ISBN 格式、作者、出版社、分类、价格非负、库存非负），ISBN 唯一性校验
- 编辑图书：数据回显，保存修改
- 删除图书：页面二次确认对话框，POST 提交，删除后重定向回列表
- 加分项：库存为 0 的图书在列表页红色标记“缺货”，1–3 册提示“仅剩 N 册”（Thymeleaf 条件渲染）
- 按当前搜索/分类/排序条件导出 CSV（UTF-8 BOM，可直接用 Excel 打开）
- 数据统计页 `/stats`：自定义 JPQL 分类聚合 + 本地 Chart.js 环形图/柱状图 + 分类明细表 + 库存预警 Top 5
- 界面：响应式管理后台风格、SVG 图标、统计卡片、操作结果 toast、自定义 dialog 删除确认弹窗、表单填写说明侧栏
- 友好 404/错误页面
- 测试：`@SpringBootTest` + MockMvc 共 10 个用例（Service CRUD/检索、实体校验、统计排序、列表与重复 ISBN、非法表单错误提示、MockMvc 增删改全流程、CSV 导出过滤、分类聚合统计、数据统计页渲染）

## 运行截图

运行截图位于 `docs/screenshots/`，已同步插入实践报告；答辩分工与高频问题见 `docs/答辩速查.md`。

## 目录结构

```
book-management/
├── pom.xml
├── db/init.sql                        # MySQL 建库建表与示例数据脚本
├── src/main/java/com/example/book/
│   ├── BookManagementApplication.java
│   ├── config/DataInitializer.java      # 首次启动初始化示例数据
│   ├── controller/BookController.java   # 列表、检索排序、新增、编辑、删除、CSV
│   ├── controller/StatsController.java  # 数据统计页
│   ├── dto/CategoryStat.java            # 分类统计 DTO
│   ├── entity/Book.java                 # JPA 实体与校验注解
│   ├── repository/BookRepository.java   # JpaRepository + JPQL 条件/聚合查询
│   └── service/BookService.java         # 分页、检索、唯一校验、增删改、统计
├── src/main/resources/
│   ├── application.properties
│   ├── static/css/style.css
│   ├── static/js/chart.umd.min.js       # 本地 Chart.js
│   ├── static/favicon.svg
│   └── templates/books/{list,form,stats}.html、templates/error.html
└── src/test/java/com/example/book/BookManagementApplicationTests.java
```

## 运行方式

### 1. 准备数据库

本项目默认连接 MySQL：`localhost:3307`，数据库 `library_db`，用户名 `root`，密码 `123456`。

也可以用环境变量覆盖：`DB_HOST`、`DB_PORT`、`DB_NAME`、`DB_USER`、`DB_PASSWORD`、`SERVER_PORT`。

例如使用本机 3306 端口的 MySQL：

```powershell
$env:DB_PORT="3306"; $env:DB_PASSWORD="你的密码"
mvn spring-boot:run
```

数据库表由 JPA `ddl-auto=update` 自动创建，首次启动自动写入 12 条示例图书；也可手工执行 `db/init.sql`。

### 2. 运行测试

```powershell
mvn test
```

测试使用 H2 内存库（MySQL 兼容模式），不依赖外部 MySQL。

### 3. 打包与运行

```powershell
mvn -DskipTests package
java -jar target/book-management-1.0.0.jar
```

浏览器访问：<http://localhost:8080/books>
