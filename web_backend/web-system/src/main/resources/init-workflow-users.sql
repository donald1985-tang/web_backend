-- ============================================
-- 工作流测试用户和角色初始化脚本
-- ============================================

USE web_backend_db;

-- ============================================
-- 1. 清理现有测试数据
-- ============================================
DELETE FROM sys_user_role WHERE user_id IN (1, 2, 3);
DELETE FROM sys_user WHERE id IN (1, 2, 3);
DELETE FROM sys_role WHERE id IN (1, 2, 3);

-- ============================================
-- 2. 创建角色
-- ============================================

-- 超级管理员角色（拥有所有权限）
INSERT INTO sys_role (id, role_name, role_code, status) VALUES
(1, '超级管理员', 'SUPER_ADMIN', 1);

-- 系统管理员角色（拥有系统管理权限）
INSERT INTO sys_role (id, role_name, role_code, status) VALUES
(2, '系统管理员', 'ADMIN', 1);

-- 普通用户角色（拥有基础权限）
INSERT INTO sys_role (id, role_name, role_code, status) VALUES
(3, '普通用户', 'USER', 1);

-- ============================================
-- 3. 创建用户
-- ============================================

-- 超级管理员用户（密码: admin123）
INSERT INTO sys_user (id, username, password, nickname, email, phone, status) VALUES
(1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU5XbDQL8I6', '超级管理员', 'admin@example.com', '13800138000', 1);

-- 系统管理员用户（密码: admin123）
INSERT INTO sys_user (id, username, password, nickname, email, phone, status) VALUES
(2, 'manager', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU5XbDQL8I6', '系统管理员', 'manager@example.com', '13800138001', 1);

-- 普通用户（密码: user123）
INSERT INTO sys_user (id, username, password, nickname, email, phone, status) VALUES
(3, 'user', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAtN2', '普通用户', 'user@example.com', '13800138002', 1);

-- ============================================
-- 4. 分配角色
-- ============================================

-- 为admin分配超级管理员角色
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- 为manager分配系统管理员角色
INSERT INTO sys_user_role (user_id, role_id) VALUES (2, 2);

-- 为user分配普通用户角色
INSERT INTO sys_user_role (user_id, role_id) VALUES (3, 3);

-- ============================================
-- 初始化完成提示
-- ============================================
SELECT '✅ 工作流测试用户和角色初始化完成！' AS message;
SELECT '👤 用户列表：' AS info;
SELECT id, username, nickname, email, phone, status FROM sys_user WHERE id IN (1, 2, 3);
SELECT '👥 角色列表：' AS info;
SELECT id, role_name, role_code, status FROM sys_role WHERE id IN (1, 2, 3);
SELECT '🔗 用户角色关系：' AS info;
SELECT ur.user_id, u.username, ur.role_id, r.role_name 
FROM sys_user_role ur 
JOIN sys_user u ON ur.user_id = u.id 
JOIN sys_role r ON ur.role_id = r.id 
WHERE ur.user_id IN (1, 2, 3);