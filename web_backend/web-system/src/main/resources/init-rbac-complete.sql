-- ============================================
-- RBAC系统完整初始化脚本（包括表结构修正和数据初始化）
-- ============================================

-- 使用数据库
USE web_backend_db;

-- ============================================
-- 1. 修正表结构
-- ============================================

-- 修正sys_menu表结构
ALTER TABLE sys_menu 
ADD COLUMN IF NOT EXISTS visible TINYINT DEFAULT 1 COMMENT '是否显示:0-隐藏,1-显示' AFTER status,
ADD COLUMN IF NOT EXISTS is_frame TINYINT DEFAULT 0 COMMENT '是否外链:0-否,1-是' AFTER path,
ADD COLUMN IF NOT EXISTS is_cache TINYINT DEFAULT 0 COMMENT '是否缓存:0-不缓存,1-缓存' AFTER is_frame,
ADD COLUMN IF NOT EXISTS query_param VARCHAR(255) COMMENT '路由参数' AFTER component,
ADD COLUMN IF NOT EXISTS create_by VARCHAR(50) COMMENT '创建人' AFTER create_time,
ADD COLUMN IF NOT EXISTS update_by VARCHAR(50) COMMENT '更新人' AFTER update_time,
ADD COLUMN IF NOT EXISTS remark VARCHAR(500) COMMENT '备注' AFTER update_by;

-- 修正sys_role表结构
ALTER TABLE sys_role
ADD COLUMN IF NOT EXISTS role_sort INT DEFAULT 0 COMMENT '显示顺序' AFTER role_code,
ADD COLUMN IF NOT EXISTS data_scope TINYINT DEFAULT 1 COMMENT '数据范围:1-全部,2-自定义,3-本部门,4-本部门及以下,5-仅本人' AFTER role_sort,
ADD COLUMN IF NOT EXISTS deleted TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除' AFTER data_scope,
ADD COLUMN IF NOT EXISTS create_by VARCHAR(50) COMMENT '创建人' AFTER create_time,
ADD COLUMN IF NOT EXISTS update_by VARCHAR(50) COMMENT '更新人' AFTER update_time,
ADD COLUMN IF NOT EXISTS remark VARCHAR(500) COMMENT '备注' AFTER update_by;

-- ============================================
-- 2. 清理现有数据
-- ============================================
DELETE FROM sys_role_menu WHERE 1=1;
DELETE FROM sys_role_api WHERE 1=1;
DELETE FROM sys_user_role WHERE 1=1;
DELETE FROM sys_menu WHERE id > 0;
DELETE FROM sys_role WHERE id > 0;
DELETE FROM sys_user WHERE id > 0;
DELETE FROM sys_api WHERE id > 0;

-- ============================================
-- 3. 创建菜单目录和菜单路由
-- ============================================

-- 一级菜单：系统管理
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, menu_sort, path, component, icon, perms, visible, status, remark) VALUES
(1, 0, '系统管理', 1, 1, '/system', NULL, 'system', NULL, 1, 1, '系统管理目录');

-- 二级菜单：用户管理
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, menu_sort, path, component, icon, perms, visible, status, remark) VALUES
(2, 1, '用户管理', 2, 1, '/system/user', 'system/user/index', 'user', 'system:user:list', 1, 1, '用户管理菜单');

-- 用户管理按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, menu_sort, path, component, icon, perms, visible, status, remark) VALUES
(21, 2, '用户查询', 3, 1, '', '', '', 'system:user:query', 1, 1, ''),
(22, 2, '用户新增', 3, 2, '', '', '', 'system:user:add', 1, 1, ''),
(23, 2, '用户修改', 3, 3, '', '', '', 'system:user:edit', 1, 1, ''),
(24, 2, '用户删除', 3, 4, '', '', '', 'system:user:remove', 1, 1, ''),
(25, 2, '用户重置密码', 3, 5, '', '', '', 'system:user:resetPwd', 1, 1, '');

-- 二级菜单：角色管理
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, menu_sort, path, component, icon, perms, visible, status, remark) VALUES
(3, 1, '角色管理', 2, 2, '/system/role', 'system/role/index', 'role', 'system:role:list', 1, 1, '角色管理菜单');

-- 角色管理按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, menu_sort, path, component, icon, perms, visible, status, remark) VALUES
(31, 3, '角色查询', 3, 1, '', '', '', 'system:role:query', 1, 1, ''),
(32, 3, '角色新增', 3, 2, '', '', '', 'system:role:add', 1, 1, ''),
(33, 3, '角色修改', 3, 3, '', '', '', 'system:role:edit', 1, 1, ''),
(34, 3, '角色删除', 3, 4, '', '', '', 'system:role:remove', 1, 1, '');

-- 二级菜单：菜单管理
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, menu_sort, path, component, icon, perms, visible, status, remark) VALUES
(4, 1, '菜单管理', 2, 3, '/system/menu', 'system/menu/index', 'menu', 'system:menu:list', 1, 1, '菜单管理菜单');

-- 菜单管理按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, menu_sort, path, component, icon, perms, visible, status, remark) VALUES
(41, 4, '菜单查询', 3, 1, '', '', '', 'system:menu:query', 1, 1, ''),
(42, 4, '菜单新增', 3, 2, '', '', '', 'system:menu:add', 1, 1, ''),
(43, 4, '菜单修改', 3, 3, '', '', '', 'system:menu:edit', 1, 1, ''),
(44, 4, '菜单删除', 3, 4, '', '', '', 'system:menu:remove', 1, 1, '');

-- 二级菜单：接口管理
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, menu_sort, path, component, icon, perms, visible, status, remark) VALUES
(5, 1, '接口管理', 2, 4, '/system/api', 'system/api/index', 'api', 'system:api:list', 1, 1, '接口管理菜单');

-- 接口管理按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, menu_sort, path, component, icon, perms, visible, status, remark) VALUES
(51, 5, '接口查询', 3, 1, '', '', '', 'system:api:query', 1, 1, ''),
(52, 5, '接口新增', 3, 2, '', '', '', 'system:api:add', 1, 1, ''),
(53, 5, '接口修改', 3, 3, '', '', '', 'system:api:edit', 1, 1, ''),
(54, 5, '接口删除', 3, 4, '', '', '', 'system:api:remove', 1, 1, '');

-- 一级菜单：监控中心
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, menu_sort, path, component, icon, perms, visible, status, remark) VALUES
(6, 0, '监控中心', 1, 2, '/monitor', NULL, 'monitor', NULL, 1, 1, '监控中心目录');

-- 二级菜单：在线用户
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, menu_sort, path, component, icon, perms, visible, status, remark) VALUES
(7, 6, '在线用户', 2, 1, '/monitor/online', 'monitor/online/index', 'online', 'monitor:online:list', 1, 1, '在线用户菜单');

-- 在线用户按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, menu_sort, path, component, icon, perms, visible, status, remark) VALUES
(71, 7, '在线用户查询', 3, 1, '', '', '', 'monitor:online:query', 1, 1, ''),
(72, 7, '在线用户强退', 3, 2, '', '', '', 'monitor:online:forceLogout', 1, 1, '');

-- 二级菜单：系统日志
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, menu_sort, path, component, icon, perms, visible, status, remark) VALUES
(8, 6, '系统日志', 2, 2, '/monitor/log', 'monitor/log/index', 'log', 'monitor:log:list', 1, 1, '系统日志菜单');

-- 系统日志按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, menu_sort, path, component, icon, perms, visible, status, remark) VALUES
(81, 8, '日志查询', 3, 1, '', '', '', 'monitor:log:query', 1, 1, ''),
(82, 8, '日志删除', 3, 2, '', '', '', 'monitor:log:remove', 1, 1, '');

-- ============================================
-- 4. 创建系统管理员角色并配置菜单权限
-- ============================================

-- 超级管理员角色（拥有所有权限）
INSERT INTO sys_role (id, role_name, role_code, role_sort, data_scope, status, remark) VALUES
(1, '超级管理员', 'SUPER_ADMIN', 1, 1, 1, '拥有系统所有权限');

-- 系统管理员角色（拥有系统管理权限）
INSERT INTO sys_role (id, role_name, role_code, role_sort, data_scope, status, remark) VALUES
(2, '系统管理员', 'ADMIN', 2, 1, 1, '拥有系统管理权限');

-- 普通用户角色（拥有基础权限）
INSERT INTO sys_role (id, role_name, role_code, role_sort, data_scope, status, remark) VALUES
(3, '普通用户', 'USER', 3, 5, 1, '拥有基础权限');

-- 为超级管理员分配所有菜单权限（菜单ID: 1-8, 21-25, 31-34, 41-44, 51-54, 71-72, 81-82）
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8),
(1, 21), (1, 22), (1, 23), (1, 24), (1, 25),
(1, 31), (1, 32), (1, 33), (1, 34),
(1, 41), (1, 42), (1, 43), (1, 44),
(1, 51), (1, 52), (1, 53), (1, 54),
(1, 71), (1, 72),
(1, 81), (1, 82);

-- 为系统管理员分配系统管理菜单权限（菜单ID: 1-5, 21-25, 31-34, 41-44, 51-54）
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2, 1), (2, 2), (2, 3), (2, 4), (2, 5),
(2, 21), (2, 22), (2, 23), (2, 24), (2, 25),
(2, 31), (2, 32), (2, 33), (2, 34),
(2, 41), (2, 42), (2, 43), (2, 44),
(2, 51), (2, 52), (2, 53), (2, 54);

-- ============================================
-- 5. 创建超级管理员用户admin
-- ============================================

-- 超级管理员用户（密码: admin123）
INSERT INTO sys_user (id, username, password, nickname, email, phone, gender, status, remark) VALUES
(1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU5XbDQL8I6', '超级管理员', 'admin@example.com', '13800138000', 1, 1, '系统超级管理员');

-- 为admin分配超级管理员角色
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1);

-- ============================================
-- 6. 创建普通管理员用户user1
-- ============================================

-- 普通管理员用户（密码: user123）
INSERT INTO sys_user (id, username, password, nickname, email, phone, gender, status, remark) VALUES
(2, 'user1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAtN2', '普通管理员', 'user1@example.com', '13800138001', 1, 1, '系统普通管理员');

-- 为user1分配系统管理员角色
INSERT INTO sys_user_role (user_id, role_id) VALUES
(2, 2);

-- ============================================
-- 7. 插入系统接口数据
-- ============================================

-- 用户管理接口
INSERT INTO sys_api (api_name, api_path, api_method, api_group, api_sort, status, remark) VALUES
('用户列表查询', '/api/system/user/list', 'GET', '用户管理', 1, 1, ''),
('用户新增', '/api/system/user/add', 'POST', '用户管理', 2, 1, ''),
('用户修改', '/api/system/user/edit', 'PUT', '用户管理', 3, 1, ''),
('用户删除', '/api/system/user/remove', 'DELETE', '用户管理', 4, 1, ''),
('用户详情', '/api/system/user/{id}', 'GET', '用户管理', 5, 1, ''),
('重置密码', '/api/system/user/resetPwd', 'PUT', '用户管理', 6, 1, '');

-- 角色管理接口
INSERT INTO sys_api (api_name, api_path, api_method, api_group, api_sort, status, remark) VALUES
('角色列表查询', '/api/system/role/list', 'GET', '角色管理', 1, 1, ''),
('角色新增', '/api/system/role/add', 'POST', '角色管理', 2, 1, ''),
('角色修改', '/api/system/role/edit', 'PUT', '角色管理', 3, 1, ''),
('角色删除', '/api/system/role/remove', 'DELETE', '角色管理', 4, 1, ''),
('角色详情', '/api/system/role/{id}', 'GET', '角色管理', 5, 1, ''),
('分配菜单', '/api/system/role/assignMenu', 'POST', '角色管理', 6, 1, ''),
('分配接口', '/api/system/role/assignApi', 'POST', '角色管理', 7, 1, '');

-- 菜单管理接口
INSERT INTO sys_api (api_name, api_path, api_method, api_group, api_sort, status, remark) VALUES
('菜单列表查询', '/api/system/menu/list', 'GET', '菜单管理', 1, 1, ''),
('菜单新增', '/api/system/menu/add', 'POST', '菜单管理', 2, 1, ''),
('菜单修改', '/api/system/menu/edit', 'PUT', '菜单管理', 3, 1, ''),
('菜单删除', '/api/system/menu/remove', 'DELETE', '菜单管理', 4, 1, ''),
('菜单详情', '/api/system/menu/{id}', 'GET', '菜单管理', 5, 1, ''),
('菜单树查询', '/api/system/menu/tree', 'GET', '菜单管理', 6, 1, '');

-- 接口管理接口
INSERT INTO sys_api (api_name, api_path, api_method, api_group, api_sort, status, remark) VALUES
('接口列表查询', '/api/system/api/list', 'GET', '接口管理', 1, 1, ''),
('接口新增', '/api/system/api/add', 'POST', '接口管理', 2, 1, ''),
('接口修改', '/api/system/api/edit', 'PUT', '接口管理', 3, 1, ''),
('接口删除', '/api/system/api/remove', 'DELETE', '接口管理', 4, 1, ''),
('接口详情', '/api/system/api/{id}', 'GET', '接口管理', 5, 1, '');

-- 登录认证接口
INSERT INTO sys_api (api_name, api_path, api_method, api_group, api_sort, status, remark) VALUES
('用户登录', '/api/auth/login', 'POST', '认证管理', 1, 1, ''),
('用户登出', '/api/auth/logout', 'POST', '认证管理', 2, 1, ''),
('获取用户信息', '/api/auth/info', 'GET', '认证管理', 3, 1, '');

-- 为超级管理员角色分配所有接口权限
INSERT INTO sys_role_api (role_id, api_id)
SELECT 1, id FROM sys_api;

-- 为系统管理员角色分配系统管理接口权限
INSERT INTO sys_role_api (role_id, api_id)
SELECT 2, id FROM sys_api WHERE api_group IN ('用户管理', '角色管理', '菜单管理', '接口管理', '认证管理');

-- ============================================
-- 初始化完成提示
-- ============================================
SELECT '✅ RBAC系统初始化数据完成！' AS message;
SELECT CONCAT('📊 菜单数量: ', COUNT(*)) AS info FROM sys_menu WHERE deleted = 0;
SELECT CONCAT('👥 角色数量: ', COUNT(*)) AS info FROM sys_role WHERE deleted = 0;
SELECT CONCAT('👤 用户数量: ', COUNT(*)) AS info FROM sys_user WHERE deleted = 0;
SELECT CONCAT('🔌 接口数量: ', COUNT(*)) AS info FROM sys_api WHERE deleted = 0;