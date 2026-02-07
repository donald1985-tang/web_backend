#!/bin/bash

# 数据库连接信息
HOST="localhost"
PORT="33060"
USER="root"
PASSWORD="12345678"
DATABASE="web_backend_db"

echo "正在连接到 MySQL 数据库..."
echo "主机: $HOST"
echo "端口: $PORT"
echo "数据库: $DATABASE"
echo ""

# 检查是否安装了 mysql 命令
if ! command -v mysql &> /dev/null; then
    echo "❌ 错误: 未找到 mysql 命令行工具"
    echo ""
    echo "请安装 MySQL 客户端:"
    echo "  brew install mysql-client"
    echo ""
    echo "或者使用完整的 MySQL 安装:"
    echo "  brew install mysql"
    echo ""
    exit 1
fi

# 执行 SQL 脚本
mysql -h "$HOST" -P "$PORT" -u "$USER" -p"$PASSWORD" << EOF
-- 创建数据库
CREATE DATABASE IF NOT EXISTS $DATABASE CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 显示结果
SHOW DATABASES LIKE '$DATABASE';

-- 使用数据库
USE $DATABASE;

-- 创建用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    status TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- 创建角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL UNIQUE COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    description VARCHAR(200) COMMENT '角色描述',
    status TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统角色表';

-- 创建用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_role (user_id, role_id),
    INDEX idx_user_id (user_id),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- 显示创建的表
SHOW TABLES;

SELECT '✅ 数据库和表创建成功!' as Result;
EOF

if [ $? -eq 0 ]; then
    echo ""
    echo "🎉 数据库初始化完成!"
else
    echo ""
    echo "❌ 数据库初始化失败,请检查连接信息和权限"
    exit 1
fi
