-- 图书管理系统数据库初始化脚本
-- 数据库版本：MySQL 8.0
-- 数据库名称：library_management
-- 说明：重复执行会删除并重建以下四张业务表，并恢复初始测试数据
-- 测试账号（密码均为 BCrypt 加密，非明文）：
--   admin / admin123（管理员，ADMIN）
--   user  / user123 （普通用户，USER）

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS library_management
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE library_management;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS borrow_record;
DROP TABLE IF EXISTS book;
DROP TABLE IF EXISTS reader;
DROP TABLE IF EXISTS sys_user;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. 系统用户表
CREATE TABLE sys_user (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL COMMENT '登录用户名',
    password VARCHAR(100) NOT NULL COMMENT '登录密码（BCrypt 加密）',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色：ADMIN-管理员，USER-普通用户',
    phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_user_username (username),
    KEY idx_sys_user_role (role),
    CONSTRAINT chk_sys_user_role CHECK (role IN ('ADMIN', 'USER'))
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '系统用户表';

-- 2. 图书信息表
CREATE TABLE book (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    isbn VARCHAR(20) NOT NULL COMMENT 'ISBN编号',
    book_name VARCHAR(100) NOT NULL COMMENT '书名',
    author VARCHAR(100) NOT NULL COMMENT '作者',
    publisher VARCHAR(100) DEFAULT NULL COMMENT '出版社',
    category VARCHAR(50) DEFAULT NULL COMMENT '图书分类',
    price DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '价格（元）',
    total_stock INT NOT NULL DEFAULT 0 COMMENT '馆藏总数',
    available_stock INT NOT NULL DEFAULT 0 COMMENT '可借数量',
    description TEXT COMMENT '图书简介',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_book_isbn (isbn),
    KEY idx_book_name (book_name),
    KEY idx_book_category (category),
    CONSTRAINT chk_book_price CHECK (price >= 0),
    CONSTRAINT chk_book_stock CHECK (total_stock >= 0 AND available_stock >= 0 AND available_stock <= total_stock)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '图书信息表';

-- 3. 读者信息表
-- user_id 用于把读者与系统登录账号关联，普通用户据此只能查看自己的借阅记录
CREATE TABLE reader (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    reader_no VARCHAR(30) NOT NULL COMMENT '读者编号',
    reader_name VARCHAR(50) NOT NULL COMMENT '读者姓名',
    gender CHAR(1) NOT NULL COMMENT '性别：男/女',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    email VARCHAR(100) DEFAULT NULL COMMENT '电子邮箱',
    user_id BIGINT DEFAULT NULL COMMENT '关联的系统用户ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_reader_no (reader_no),
    UNIQUE KEY uk_reader_user_id (user_id),
    KEY idx_reader_name (reader_name),
    KEY idx_reader_phone (phone),
    CONSTRAINT fk_reader_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT chk_reader_gender CHECK (gender IN ('男', '女'))
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '读者信息表';

-- 4. 借阅记录表
CREATE TABLE borrow_record (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    book_id BIGINT NOT NULL COMMENT '图书ID',
    reader_id BIGINT NOT NULL COMMENT '读者ID',
    borrow_time DATETIME NOT NULL COMMENT '借阅时间',
    return_time DATETIME DEFAULT NULL COMMENT '归还时间，未归还为 NULL',
    status VARCHAR(20) NOT NULL DEFAULT 'BORROWED' COMMENT '状态：BORROWED-借阅中，RETURNED-已归还',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_borrow_book_id (book_id),
    KEY idx_borrow_reader_id (reader_id),
    KEY idx_borrow_status (status),
    KEY idx_borrow_time (borrow_time),
    CONSTRAINT fk_borrow_book FOREIGN KEY (book_id) REFERENCES book (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_borrow_reader FOREIGN KEY (reader_id) REFERENCES reader (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_borrow_status CHECK (status IN ('BORROWED', 'RETURNED')),
    CONSTRAINT chk_borrow_return_time CHECK (
        (status = 'BORROWED' AND return_time IS NULL)
        OR (status = 'RETURNED' AND return_time IS NOT NULL AND return_time >= borrow_time)
    )
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '借阅记录表';

-- ============================================================
-- 测试数据
-- ============================================================

-- 系统用户（2 条）：密码使用 BCrypt（cost=10）加密
-- admin 明文密码：admin123，user 明文密码：user123
INSERT INTO sys_user (id, username, password, real_name, role, phone, create_time)
VALUES (1, 'admin', '$2a$10$TbvA76OWOXppsh/asjvax.PP37eM.7WqSnfWBj7jBwxebyNZ4EmJy', '系统管理员', 'ADMIN', '13800000001', '2026-01-01 09:00:00'),
       (2, 'user', '$2a$10$eD.eCc0lTw7qC9Pm.N7NOOdxM1b6zLykAFBopaBUc2VjvT8LYcp4m', '普通用户', 'USER', '13800000002', '2026-01-05 10:00:00');

-- 图书信息（15 本，覆盖 7 个分类）
INSERT INTO book (id, isbn, book_name, author, publisher, category, price, total_stock, available_stock, description, create_time)
VALUES (1, '9787115428028', 'Java核心技术 卷I（原书第12版）', '凯·S.霍斯特曼', '人民邮电出版社', '计算机', 119.00, 5, 5,
        '全面讲解Java语言核心语法、面向对象、集合、并发与常用API，适合Java入门与进阶。', '2026-03-01 09:00:00'),
       (2, '9787115545381', 'Vue.js 3.0 企业级应用开发实战', '孙卫琴', '人民邮电出版社', '计算机', 89.00, 3, 2,
        '介绍Vue 3组合式API、组件化开发、路由、状态管理及企业级项目实践。', '2026-03-01 09:05:00'),
       (3, '9787115563439', '深入理解计算机系统（原书第3版）', '兰德尔·E.布莱恩特', '机械工业出版社', '计算机', 139.00, 4, 4,
        '从程序员的视角讲解计算机系统的组成、数据表示、汇编、存储层次与并发。', '2026-03-01 09:10:00'),
       (4, '9787111544937', '算法导论（原书第3版）', '托马斯·H.科尔曼', '机械工业出版社', '计算机', 128.00, 3, 3,
        '系统介绍算法设计与分析的基本方法，涵盖排序、图算法、动态规划等经典内容。', '2026-03-01 09:15:00'),
       (5, '9787020002207', '红楼梦', '曹雪芹', '人民文学出版社', '文学', 59.70, 6, 6,
        '中国古典四大名著之一，以贾宝玉、林黛玉的爱情悲剧为主线展现贾府兴衰。', '2026-03-01 09:20:00'),
       (6, '9787020104345', '平凡的世界（全三册）', '路遥', '人民文学出版社', '文学', 108.00, 4, 4,
        '以孙少安、孙少平兄弟的奋斗历程为主线，展现改革开放时期中国城乡社会生活。', '2026-03-01 09:25:00'),
       (7, '9787506365437', '活着', '余华', '作家出版社', '文学', 45.00, 5, 4,
        '讲述福贵在时代变迁中经历家庭变故、依然坚韧活着的人生故事。', '2026-03-01 09:30:00'),
       (8, '9787020024759', '围城', '钱锺书', '人民文学出版社', '文学', 39.00, 3, 3,
        '以幽默讽刺的笔触描绘抗战时期知识分子的婚姻、生活与人生困境。', '2026-03-01 09:35:00'),
       (9, '9787101003048', '史记（全十册）', '司马迁', '中华书局', '历史', 288.00, 2, 2,
        '中国第一部纪传体通史，记载从上古传说至汉武帝时期的历史。', '2026-03-01 09:40:00'),
       (10, '9787508647357', '人类简史：从动物到上帝', '尤瓦尔·赫拉利', '中信出版社', '历史', 68.00, 4, 3,
        '从认知革命、农业革命到科学革命，梳理人类文明演化的宏大历程。', '2026-03-01 09:45:00'),
       (11, '9787535732309', '时间简史', '史蒂芬·霍金', '湖南科学技术出版社', '科学', 45.00, 3, 3,
        '介绍宇宙起源、黑洞、时间箭头等现代宇宙学与物理学前沿知识。', '2026-03-01 09:50:00'),
       (12, '9787115373991', '浪潮之巅（第四版）', '吴军', '人民邮电出版社', '科学', 99.00, 2, 2,
        '讲述全球科技产业的发展规律与代表性科技公司的兴衰历程。', '2026-03-01 09:55:00'),
       (13, '9787508684031', '经济学原理（第7版）', '格里高利·曼昆', '中信出版社', '经济管理', 128.00, 3, 3,
        '深入浅出地介绍微观经济学与宏观经济学的基本原理和现实应用。', '2026-03-01 10:00:00'),
       (14, '9787108059642', '艺术的故事', '贡布里希', '生活·读书·新知三联书店', '艺术', 280.00, 2, 2,
        '以通俗流畅的叙述梳理从史前到现代的艺术发展史，是经典艺术入门读物。', '2026-03-01 10:05:00'),
       (15, '9787100158633', '西方哲学史', '伯特兰·罗素', '商务印书馆', '哲学', 78.00, 2, 2,
        '以社会政治与思想文化为背景，评述西方哲学发展历程及主要哲学家思想。', '2026-03-01 10:10:00');

-- 读者信息（8 条）
-- 读者 R2026003（王强，id=3）关联普通用户 user（sys_user.id=2），用于验证普通用户仅查看自己的借阅记录
INSERT INTO reader (id, reader_no, reader_name, gender, phone, email, user_id, create_time)
VALUES (1, 'R2026001', '张伟', '男', '13800138001', 'zhangwei@example.com', NULL, '2026-09-01 09:00:00'),
       (2, 'R2026002', '李娜', '女', '13800138002', 'lina@example.com', NULL, '2026-09-01 09:05:00'),
       (3, 'R2026003', '王强', '男', '13800138003', 'wangqiang@example.com', 2, '2026-09-01 09:10:00'),
       (4, 'R2026004', '刘洋', '女', '13800138004', 'liuyang@example.com', NULL, '2026-09-01 09:15:00'),
       (5, 'R2026005', '陈静', '女', '13800138005', 'chenjing@example.com', NULL, '2026-09-01 09:20:00'),
       (6, 'R2026006', '杨帆', '男', '13800138006', 'yangfan@example.com', NULL, '2026-09-01 09:25:00'),
       (7, 'R2026007', '赵敏', '女', '13800138007', 'zhaomin@example.com', NULL, '2026-09-01 09:30:00'),
       (8, 'R2026008', '周涛', '男', '13800138008', 'zhoutao@example.com', NULL, '2026-09-01 09:35:00');

-- 借阅记录（5 条：2 条已归还，3 条借阅中）
-- 借阅中的图书：book_id = 2、7、10，对应 book.available_stock 已减 1
INSERT INTO borrow_record (id, book_id, reader_id, borrow_time, return_time, status, create_time)
VALUES (1, 1, 1, '2026-11-12 09:30:00', '2026-12-02 16:20:00', 'RETURNED', '2026-11-12 09:30:00'),
       (2, 5, 2, '2026-11-20 14:10:00', '2026-12-09 10:05:00', 'RETURNED', '2026-11-20 14:10:00'),
       (3, 2, 3, '2026-12-10 10:15:00', NULL, 'BORROWED', '2026-12-10 10:15:00'),
       (4, 7, 4, '2026-12-12 15:40:00', NULL, 'BORROWED', '2026-12-12 15:40:00'),
       (5, 10, 5, '2026-12-15 09:05:00', NULL, 'BORROWED', '2026-12-15 09:05:00');
