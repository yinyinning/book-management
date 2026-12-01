CREATE DATABASE IF NOT EXISTS book_management DEFAULT CHARACTER SET utf8mb4;
USE book_management;

DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
`id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
`username` VARCHAR(50) NOT NULL COMMENT '用户名',
`password` VARCHAR(100) NOT NULL COMMENT '密码（加密存储）',
`role` TINYINT NOT NULL DEFAULT 0 COMMENT '角色：0=普通用户，1=管理员，2=测试账号',
`status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1=正常，0=禁用',
`create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
`update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
`email` VARCHAR(100) DEFAULT NULL COMMENT '用户绑定邮箱',
`avatar` VARCHAR(255) DEFAULT NULL COMMENT '用户上传的头像',
PRIMARY KEY (`id`),
UNIQUE KEY `uk_username` (`username`),
UNIQUE KEY `uk_email` (`email`)
)ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT '用户表';

DROP TABLE IF EXISTS `book`;
CREATE TABLE `book` (
`id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '图书ID',
`isbn` VARCHAR(20) NOT NULL COMMENT 'ISBN号',
`title` VARCHAR(100) NOT NULL COMMENT '书名',
`author` VARCHAR(50) DEFAULT NULL COMMENT '作者',
`publisher` VARCHAR(100) DEFAULT NULL COMMENT '出版社',
`create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
`update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
PRIMARY KEY (`id`),
UNIQUE KEY `uk_isbn` (`isbn`)
)ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书表';

DROP TABLE IF EXISTS `borrow_record`;
CREATE TABLE `borrow_record` (
`id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
`user_id` BIGINT NOT NULL COMMENT '用户ID',
`book_copy_id` BIGINT NOT NULL COMMENT '副本ID',
`borrow_time` DATETIME NOT NULL COMMENT '借出时间',
`due_time` DATETIME NOT NULL COMMENT '应还时间',
`return_time` DATETIME DEFAULT NULL COMMENT '实际归还时间',
`status` TINYINT NOT NULL DEFAULT 0 COMMENT '0=借出中，1=已归还，2=逾期已还',
PRIMARY KEY (`id`),
KEY `idx_user_id` (`user_id`),
KEY `idx_book_copy_id` (`book_copy_id`)
)ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='借阅记录表';

DROP TABLE IF EXISTS `book_type`;
CREATE TABLE `book_type` (
`id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '类型ID',
`name` VARCHAR(100) NOT NULL COMMENT '类型名',
PRIMARY KEY (`id`),
UNIQUE KEY uk_name (`name`)
)ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书类型表';

DROP TABLE IF EXISTS `book_type_rel`;
CREATE TABLE `book_type_rel` (
`book_id` BIGINT NOT NULL COMMENT '图书ID',
`type_id` BIGINT NOT NULL COMMENT '类型ID',
PRIMARY KEY (`book_id`,`type_id`),
KEY `idx_type_id` (`type_id`)
)ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='类型关联表';

DROP TABLE IF EXISTS `book_copy`;
CREATE TABLE `book_copy` (
`id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '副本ID',
`book_id` BIGINT NOT NULL COMMENT '图书ID',
`barcode` VARCHAR(100) NOT NULL COMMENT '条码/馆藏编码',
`status` TINYINT NOT NULL DEFAULT 0 COMMENT '图书副本状态：0=在馆，1=借出，2=损坏',
PRIMARY KEY (`id`),
UNIQUE KEY uk_barcode (`barcode`),
KEY idx_book_id (`book_id`)
)ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书副本表';

DROP TABLE IF EXISTS `announcement`;
CREATE TABLE `announcement` (
`id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '通告ID',
`title` VARCHAR(100) NOT NULL COMMENT '标题',
`content` TEXT NOT NULL COMMENT '内容',
`type` TINYINT NOT NULL DEFAULT 0 COMMENT '通告类型：0=公告,1=申诉',
`publisher_id` BIGINT NOT NULL COMMENT '发布人ID',
`publish_time` DATETIME NOT NULL COMMENT '发布时间',
PRIMARY KEY (`id`),
KEY idx_publisher_id (`publisher_id`)
)ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通告表';

-- ===================== 预置测试数据 =====================
-- 用户账号（admin/user1/user2，密码均为 123456）由后端 AdminInitializer 启动时创建，
-- 不在 SQL 里写 bcrypt 密文。下方 borrow_record / announcement 引用的用户 id
-- （1=admin、2=user1、3=user2）与 AdminInitializer 里固定的 id 一致。

INSERT INTO `book` (`id`,`isbn`,`title`,`author`,`publisher`) VALUES
(1,'9787115426413','Java核心技术','Cay S. Horstmann','机械工业出版社'),
(2,'9787111607793','深入理解Java虚拟机','周志明','机械工业出版社'),
(3,'9787115216878','算法导论','Thomas H. Cormen','机械工业出版社'),
(4,'9787020002207','红楼梦','曹雪芹','人民文学出版社'),
(5,'9787506365437','活着','余华','作家出版社'),
(6,'9787115546080','计算机网络','谢希仁','电子工业出版社');

INSERT INTO `book_type` (`id`,`name`) VALUES
(1,'计算机'),(2,'文学'),(3,'经典'),(4,'网络');

INSERT INTO `book_type_rel` (`book_id`,`type_id`) VALUES
(1,1),(2,1),(3,1),(4,2),(4,3),(5,2),(5,3),(6,1),(6,4);

INSERT INTO `book_copy` (`id`,`book_id`,`barcode`,`status`) VALUES
(1,1,'BC-0001',0),
(2,1,'BC-0002',1),
(3,2,'BC-0003',0),
(4,2,'BC-0004',0),
(5,3,'BC-0005',0),
(6,3,'BC-0006',1),
(7,4,'BC-0007',0),
(8,4,'BC-0008',0),
(9,5,'BC-0009',0),
(10,5,'BC-0010',1),
(11,6,'BC-0011',0),
(12,6,'BC-0012',0);

INSERT INTO `borrow_record` (`id`,`user_id`,`book_copy_id`,`borrow_time`,`due_time`,`return_time`,`status`) VALUES
(1,2,2,'2026-11-01 10:00:00','2026-12-01 10:00:00',NULL,0),
(2,3,6,'2026-11-10 10:00:00','2026-12-10 10:00:00',NULL,0),
(3,2,10,'2026-11-05 10:00:00','2026-12-05 10:00:00',NULL,0),
(4,2,1,'2026-10-01 10:00:00','2026-10-31 10:00:00','2026-10-20 10:00:00',1),
(5,3,3,'2026-09-01 10:00:00','2026-10-01 10:00:00','2026-10-15 10:00:00',2);

INSERT INTO `announcement` (`id`,`title`,`content`,`type`,`publisher_id`,`publish_time`) VALUES
(1,'欢迎使用图书管理系统','测试账号 admin/123456；普通用户 user1、user2 密码均为 123456。',0,1,'2026-11-01 09:00:00'),
(2,'图书馆开放时间调整','本周起图书馆开放时间调整为 8:00-22:00。',0,1,'2026-11-15 09:00:00'),
(3,'图书逾期提醒','请各位读者按时归还图书，逾期将影响借阅资格。',0,1,'2026-11-20 09:00:00'),
(4,'借阅记录有误','我借的一本书已经归还，但记录里还显示借出中，请帮忙核实。',1,2,'2026-11-25 09:00:00');
