-- ============================================================
-- 登录 + 角色菜单（RBAC）初始化脚本
-- 数据库：paydemo（与 application.yml 中 spring.datasource.url 保持一致）
-- 执行后即可使用 admin / admin123 登录
-- ============================================================

-- 用户表（已存在则跳过）
CREATE TABLE IF NOT EXISTS xdj_user (
    id      INT NOT NULL AUTO_INCREMENT COMMENT '主键',
    name    VARCHAR(64) NOT NULL COMMENT '用户名',
    age     INT DEFAULT 0 COMMENT '年龄',
    address VARCHAR(255) DEFAULT NULL COMMENT '地址',
    pwd     VARCHAR(64) DEFAULT NULL COMMENT '密码：MD5+盐+100次迭代',
    salt    VARCHAR(32) DEFAULT NULL COMMENT '密码盐',
    role    VARCHAR(128) DEFAULT NULL COMMENT '角色编码，多个用逗号分隔',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='用户表';

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id          INT NOT NULL AUTO_INCREMENT COMMENT '主键',
    role_code   VARCHAR(64) NOT NULL COMMENT '角色编码，如 admin',
    role_name   VARCHAR(64) NOT NULL COMMENT '角色名称',
    description VARCHAR(255) DEFAULT NULL COMMENT '角色描述',
    status      TINYINT DEFAULT 1 COMMENT '状态：1启用 0禁用',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (role_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='角色表';

-- 菜单/权限表
CREATE TABLE IF NOT EXISTS sys_menu (
    id        INT NOT NULL AUTO_INCREMENT COMMENT '主键',
    parent_id INT DEFAULT 0 COMMENT '父级菜单ID，0为顶级',
    menu_name VARCHAR(64) NOT NULL COMMENT '菜单名称',
    path      VARCHAR(255) DEFAULT NULL COMMENT '路由地址',
    component VARCHAR(255) DEFAULT NULL COMMENT '前端组件',
    perms     VARCHAR(255) DEFAULT NULL COMMENT '权限标识，如 system:role:list',
    icon      VARCHAR(64) DEFAULT NULL COMMENT '图标',
    menu_type CHAR(1) DEFAULT 'M' COMMENT '类型：M目录 C菜单 F按钮',
    sort      INT DEFAULT 0 COMMENT '排序',
    visible   TINYINT DEFAULT 1 COMMENT '是否显示：1显示 0隐藏',
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='菜单权限表';

-- 角色-菜单关联表
CREATE TABLE IF NOT EXISTS sys_role_menu (
    id      INT NOT NULL AUTO_INCREMENT COMMENT '主键',
    role_id INT NOT NULL COMMENT '角色ID',
    menu_id INT NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_menu (role_id, menu_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='角色菜单关联表';

-- ------------------------- 初始化数据 -------------------------

-- 角色：admin 超级管理员 + user 普通用户
INSERT IGNORE INTO sys_role (id, role_code, role_name, description, status) VALUES
(1, 'admin', '超级管理员', '拥有系统全部菜单与权限', 1),
(2, 'user', '普通用户', '仅可查看数据查询菜单', 1);

-- 菜单
INSERT IGNORE INTO sys_menu (id, parent_id, menu_name, path, component, perms, icon, menu_type, sort, visible) VALUES
(1, 0, '系统管理', '/system', 'Layout', NULL, 'setting', 'M', 1, 1),
(2, 1, '用户管理', '/system/user', 'system/user/index', 'system:user:list', 'user', 'C', 1, 1),
(3, 1, '角色管理', '/system/role', 'system/role/index', 'system:role:list', 'peoples', 'C', 2, 1),
(4, 1, '菜单管理', '/system/menu', 'system/menu/index', 'system:menu:list', 'tree-table', 'C', 3, 1),
(5, 0, '数据查询', '/data/query', 'data/query/index', 'data:query:list', 'search', 'C', 2, 1),
(6, 2, '用户新增', NULL, NULL, 'system:user:add', NULL, 'F', 1, 1),
(7, 3, '角色授权', NULL, NULL, 'system:role:auth', NULL, 'F', 1, 1);

-- admin 角色拥有全部菜单（含按钮权限）
INSERT IGNORE INTO sys_role_menu (id, role_id, menu_id) VALUES
(1, 1, 1), (2, 1, 2), (3, 1, 3), (4, 1, 4), (5, 1, 5), (6, 1, 6), (7, 1, 7);

-- user 角色仅拥有数据查询菜单
INSERT IGNORE INTO sys_role_menu (id, role_id, menu_id) VALUES
(8, 2, 5);

-- 可选：创建 admin 登录账号，密码 admin123（MD5 + 盐 admin，迭代 100 次）
-- 如果 xdj_user 表已存在同名账号则自动跳过；已有账号可直接执行：
-- UPDATE xdj_user SET role = 'admin' WHERE name = 'admin';
INSERT IGNORE INTO xdj_user (id, name, age, address, pwd, salt, role) VALUES
(9999, 'admin', 18, '系统管理员', 'c734c155c29a3bcc76bfdcac54dd6a60', 'admin', 'admin');
