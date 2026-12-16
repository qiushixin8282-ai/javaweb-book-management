-- 图书信息管理系统数据库初始化脚本（MySQL 8）
CREATE DATABASE IF NOT EXISTS library_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE library_db;

CREATE TABLE IF NOT EXISTS books (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '记录编号',
    title       VARCHAR(100) NOT NULL COMMENT '书名',
    isbn        VARCHAR(20)  NOT NULL COMMENT 'ISBN（唯一）',
    author      VARCHAR(60)  NOT NULL COMMENT '作者',
    publisher   VARCHAR(100) NOT NULL COMMENT '出版社',
    price       DECIMAL(10, 2) NOT NULL COMMENT '价格',
    stock       INT          NOT NULL COMMENT '库存',
    category    VARCHAR(30)  NOT NULL COMMENT '分类',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_books_isbn (isbn),
    CONSTRAINT chk_books_price CHECK (price >= 0),
    CONSTRAINT chk_books_stock CHECK (stock >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '图书信息表';

INSERT INTO books (title, isbn, author, publisher, price, stock, category) VALUES
('Java 核心技术 卷 I', '978-7-111-54742-6', 'Cay S. Horstmann', '机械工业出版社', 89.00, 12, '计算机'),
('深入理解 Java 虚拟机', '978-7-111-64145-4', '周志明', '机械工业出版社', 129.00, 0, '计算机'),
('Spring Boot 实战', '978-7-115-53908-3', 'Craig Walls', '人民邮电出版社', 79.00, 8, '计算机'),
('活着', '978-7-5063-6543-7', '余华', '作家出版社', 39.50, 20, '文学'),
('百年孤独', '978-7-5442-5399-4', '加西亚·马尔克斯', '南海出版公司', 55.00, 5, '文学'),
('围城', '978-7-02-002475-6', '钱钟书', '人民文学出版社', 36.00, 7, '文学'),
('万历十五年', '978-7-101-05203-3', '黄仁宇', '中华书局', 42.00, 3, '历史'),
('人类简史', '978-7-5086-4735-7', '尤瓦尔·赫拉利', '中信出版社', 68.00, 0, '历史'),
('时间简史', '978-7-5357-3230-9', '史蒂芬·霍金', '湖南科学技术出版社', 45.00, 6, '科学'),
('经济学原理', '978-7-301-25720-5', 'N.格里高利·曼昆', '北京大学出版社', 88.00, 4, '经济管理'),
('艺术的故事', '978-7-80746-328-7', '贡布里希', '广西美术出版社', 280.00, 2, '艺术'),
('算法导论', '978-7-111-40701-0', 'Thomas H. Cormen', '机械工业出版社', 128.00, 9, '计算机');
