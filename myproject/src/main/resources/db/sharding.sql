-- ============================================================
-- Sharding-JDBC 分库分表初始化脚本
-- 逻辑表：xdj_user
-- 数据源 ds0：localhost:3306/paydemo（原数据库）
-- 数据源 ds1：localhost:3307/paydemo（新增数据库）
-- 分库规则：ds$->{(id % 4).intdiv(2)}
--    id % 4 = 0、1 -> ds0
--    id % 4 = 2、3 -> ds1
-- 分表规则：xdj_user_$->{id % 2}
--    id 偶数 -> xdj_user_0
--    id 奇数 -> xdj_user_1
-- 最终路由：
--    id % 4 = 0 -> ds0.xdj_user_0
--    id % 4 = 1 -> ds0.xdj_user_1
--    id % 4 = 2 -> ds1.xdj_user_0
--    id % 4 = 3 -> ds1.xdj_user_1
-- ============================================================

-- ------------------------- 在 3306 实例执行 -------------------------
-- CREATE TABLE IF NOT EXISTS xdj_user_0 LIKE xdj_user;
-- CREATE TABLE IF NOT EXISTS xdj_user_1 LIKE xdj_user;
-- INSERT IGNORE INTO xdj_user_0 SELECT * FROM xdj_user WHERE (id % 4) = 0;
-- INSERT IGNORE INTO xdj_user_1 SELECT * FROM xdj_user WHERE (id % 4) = 1;
-- RENAME TABLE xdj_user TO xdj_user_bak;

-- ------------------------- 在 3307 实例执行 -------------------------
-- CREATE DATABASE IF NOT EXISTS paydemo DEFAULT CHARACTER SET utf8mb4;
-- USE paydemo;

CREATE TABLE IF NOT EXISTS xdj_user_0 (
    id      INT NOT NULL AUTO_INCREMENT COMMENT '主键',
    name    VARCHAR(64) NOT NULL COMMENT '用户名',
    age     INT DEFAULT 0 COMMENT '年龄',
    address VARCHAR(255) DEFAULT NULL COMMENT '地址',
    pwd     VARCHAR(64) DEFAULT NULL COMMENT '密码：MD5+盐+100次迭代',
    salt    VARCHAR(32) DEFAULT NULL COMMENT '密码盐',
    role    VARCHAR(128) DEFAULT NULL COMMENT '角色编码，多个用逗号分隔',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='用户表分片0';

CREATE TABLE IF NOT EXISTS xdj_user_1 LIKE xdj_user_0;

-- 原库 xdj_user 数据按路由规则导入分片表，例如原 admin（id=9999，9999 % 4 = 3）：
-- INSERT IGNORE INTO xdj_user_1 VALUES (9999, 'admin', 18, '系统管理员', 'c734c155c29a3bcc76bfdcac54dd6a60', 'admin', 'admin');
