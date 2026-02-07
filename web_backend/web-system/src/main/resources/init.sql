-- 创建数据库
CREATE DATABASE IF NOT EXISTS web_backend_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE web_backend_db;

-- ============================================
-- 用户管理
-- ============================================

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像URL',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    gender TINYINT DEFAULT 0 COMMENT '性别:0-未知,1-男,2-女',
    status TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_by VARCHAR(50) COMMENT '更新人',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_username (username),
    INDEX idx_status (status),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- ============================================
-- 角色管理
-- ============================================

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    role_sort INT DEFAULT 0 COMMENT '显示顺序',
    data_scope TINYINT DEFAULT 1 COMMENT '数据范围:1-全部,2-自定义,3-本部门,4-本部门及以下,5-仅本人',
    status TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_by VARCHAR(50) COMMENT '更新人',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_role_code (role_code),
    INDEX idx_status (status),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统角色表';

-- ============================================
-- 菜单管理
-- ============================================

-- 菜单表
CREATE TABLE IF NOT EXISTS sys_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '菜单ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    menu_type TINYINT NOT NULL COMMENT '菜单类型:1-目录,2-菜单,3-按钮',
    menu_sort INT DEFAULT 0 COMMENT '显示顺序',
    path VARCHAR(200) COMMENT '路由地址',
    component VARCHAR(255) COMMENT '组件路径',
    query_param VARCHAR(255) COMMENT '路由参数',
    is_frame TINYINT DEFAULT 0 COMMENT '是否外链:0-否,1-是',
    is_cache TINYINT DEFAULT 0 COMMENT '是否缓存:0-不缓存,1-缓存',
    visible TINYINT DEFAULT 1 COMMENT '是否显示:0-隐藏,1-显示',
    status TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    perms VARCHAR(100) COMMENT '权限标识',
    icon VARCHAR(100) COMMENT '菜单图标',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_by VARCHAR(50) COMMENT '更新人',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_parent_id (parent_id),
    INDEX idx_menu_type (menu_type),
    INDEX idx_status (status),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统菜单表';

-- ============================================
-- 接口管理
-- ============================================

-- 接口表
CREATE TABLE IF NOT EXISTS sys_api (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '接口ID',
    api_name VARCHAR(100) NOT NULL COMMENT '接口名称',
    api_path VARCHAR(255) NOT NULL COMMENT '接口路径',
    api_method VARCHAR(10) NOT NULL COMMENT '请求方法:GET,POST,PUT,DELETE等',
    api_group VARCHAR(50) COMMENT '接口分组',
    api_sort INT DEFAULT 0 COMMENT '显示顺序',
    status TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_by VARCHAR(50) COMMENT '更新人',
    remark VARCHAR(500) COMMENT '备注',
    UNIQUE KEY uk_path_method (api_path, api_method),
    INDEX idx_api_group (api_group),
    INDEX idx_status (status),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统接口表';

-- ============================================
-- 关联关系表
-- ============================================

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_role (user_id, role_id),
    INDEX idx_user_id (user_id),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- 角色菜单关联表
CREATE TABLE IF NOT EXISTS sys_role_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_role_menu (role_id, menu_id),
    INDEX idx_role_id (role_id),
    INDEX idx_menu_id (menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色菜单关联表';

-- 角色接口关联表
CREATE TABLE IF NOT EXISTS sys_role_api (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    api_id BIGINT NOT NULL COMMENT '接口ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_role_api (role_id, api_id),
    INDEX idx_role_id (role_id),
    INDEX idx_api_id (api_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色接口关联表';

-- ============================================
-- 初始化数据
-- ============================================

-- 插入超级管理员用户 (密码: admin123)
INSERT INTO sys_user (username, password, nickname, status) 
VALUES ('admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU5XbDQL8I6', '超级管理员', 1)
ON DUPLICATE KEY UPDATE username=username;

-- 插入超级管理员角色
INSERT INTO sys_role (role_name, role_code, role_sort, status) 
VALUES ('超级管理员', 'SUPER_ADMIN', 1, 1)
ON DUPLICATE KEY UPDATE role_code=role_code;

-- 插入普通管理员角色
INSERT INTO sys_role (role_name, role_code, role_sort, status) 
VALUES ('普通管理员', 'ADMIN', 2, 1)
ON DUPLICATE KEY UPDATE role_code=role_code;

-- 插入普通用户角色
INSERT INTO sys_role (role_name, role_code, role_sort, status) 
VALUES ('普通用户', 'USER', 3, 1)
ON DUPLICATE KEY UPDATE role_code=role_code;

-- 给超级管理员分配角色
INSERT INTO sys_user_role (user_id, role_id) 
SELECT u.id, r.id FROM sys_user u, sys_role r 
WHERE u.username = 'admin' AND r.role_code = 'SUPER_ADMIN'
ON DUPLICATE KEY UPDATE user_id=user_id;

-- 插入系统管理菜单
INSERT INTO sys_menu (menu_name, parent_id, menu_type, menu_sort, path, component, icon, perms, visible, status) VALUES
('系统管理', 0, 1, 1, '/system', NULL, 'system', NULL, 1, 1),
('用户管理', 1, 2, 1, '/system/user', 'system/user/index', 'user', 'system:user:list', 1, 1),
('角色管理', 1, 2, 2, '/system/role', 'system/role/index', 'role', 'system:role:list', 1, 1),
('菜单管理', 1, 2, 3, '/system/menu', 'system/menu/index', 'menu', 'system:menu:list', 1, 1),
('接口管理', 1, 2, 4, '/system/api', 'system/api/index', 'api', 'system:api:list', 1, 1)
ON DUPLICATE KEY UPDATE menu_name=menu_name;
