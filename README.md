# 图书信息管理系统（Java Web 期末大作业）

基于 **Spring Boot + Spring MVC + Thymeleaf + Spring Data JPA + MySQL 8** 的图书信息管理系统，包含完整源码、实践报告与操作演示视频。

## 交付物

- 实践报告：[图书信息管理系统-实践报告.docx](./图书信息管理系统-实践报告.docx)
- 答辩演示 PPT（通俗版）：[图书信息管理系统-答辩演示.pptx](./图书信息管理系统-答辩演示.pptx)
- 答辩稿与分工：[图书信息管理系统-答辩稿与分工.docx](./图书信息管理系统-答辩稿与分工.docx)
- 操作演示视频：[图书信息管理系统-操作演示.mp4](./图书信息管理系统-操作演示.mp4)
- 项目源码：[book-management](./book-management)
- 答辩速查：[book-management/docs/答辩速查.md](./book-management/docs/答辩速查.md)

## 主要功能

- 图书分页列表（Pageable，每页 6 条）、统计卡片
- 按书名 / 作者模糊搜索，分类筛选，按价格 / 库存 / 书名排序
- 新增、编辑（数据回显）、删除（自定义确认弹窗 + POST + PRG）
- 表单校验：必填、ISBN 格式与唯一性、价格非负、库存非负
- 加分项：库存为 0 红色缺货标记、低库存提醒、CSV 导出、Chart.js 数据统计图表
- 10 个 `@SpringBootTest` + MockMvc 测试用例
- Maven 打包可执行 JAR，`java -jar` 运行

## 技术栈

Spring Boot 3.5.16 · Spring MVC · Thymeleaf · Spring Data JPA · MySQL 8 · Chart.js · Maven

## 快速运行

```bash
cd book-management
mvn clean package
java -jar target/book-management-1.0.0.jar
```

默认连接 `localhost:3307/library_db`（用户 `root`，密码 `123456`），可用环境变量 `DB_HOST`、`DB_PORT`、`DB_NAME`、`DB_USER`、`DB_PASSWORD` 覆盖，详见 [book-management/README.md](./book-management/README.md)。

启动后访问：

- 图书列表：http://localhost:8080/books
- 数据统计：http://localhost:8080/stats

## 界面预览

![图书列表](book-management/docs/screenshots/01-list.png)

![数据统计](book-management/docs/screenshots/09-stats.png)

## 小组成员

- 李承宸（f24011127）
- 邱时新（f24011405）
- 李一聪（F24011512）
- 李心宇（f24011208）

班级：f240117、f240115（本组不设组长）。具体分工见实践报告第五章与 `book-management/docs/答辩速查.md`。
