package com.example.web_backend.system.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

/**
 * 数据库创建工具
 * 独立运行,用于创建数据库
 */
public class CreateDatabase {

    private static final String HOST = "localhost";
    private static final int PORT = 33060;
    private static final String USERNAME = "root";
    private static final String PASSWORD = "12345678";
    private static final String DATABASE_NAME = "web_backend_db";

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("开始创建数据库...");
        System.out.println("========================================");
        System.out.println("主机: " + HOST);
        System.out.println("端口: " + PORT);
        System.out.println("数据库: " + DATABASE_NAME);
        System.out.println("========================================");
        System.out.println();

        // 连接到MySQL服务器(不指定数据库)
        String url = String.format(
                "jdbc:mysql://%s:%d/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai",
                HOST, PORT);

        try (Connection conn = DriverManager.getConnection(url, USERNAME, PASSWORD);
                Statement stmt = conn.createStatement()) {

            System.out.println("✅ 成功连接到 MySQL 服务器");

            // 创建数据库
            String createDbSql = String.format(
                    "CREATE DATABASE IF NOT EXISTS %s CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci",
                    DATABASE_NAME);
            stmt.executeUpdate(createDbSql);
            System.out.println("✅ 数据库 " + DATABASE_NAME + " 创建成功或已存在");

            // 选择数据库
            stmt.executeUpdate("USE " + DATABASE_NAME);
            System.out.println("✅ 已切换到数据库 " + DATABASE_NAME);

            // 创建用户表
            String createUserTable = """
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
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表'
                    """;
            stmt.executeUpdate(createUserTable);
            System.out.println("✅ 表 sys_user 创建成功");

            // 创建角色表
            String createRoleTable = """
                    CREATE TABLE IF NOT EXISTS sys_role (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
                        role_name VARCHAR(50) NOT NULL UNIQUE COMMENT '角色名称',
                        role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
                        description VARCHAR(200) COMMENT '角色描述',
                        status TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
                        create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                        update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                        INDEX idx_role_code (role_code)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统角色表'
                    """;
            stmt.executeUpdate(createRoleTable);
            System.out.println("✅ 表 sys_role 创建成功");

            // 创建用户角色关联表
            String createUserRoleTable = """
                    CREATE TABLE IF NOT EXISTS sys_user_role (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
                        user_id BIGINT NOT NULL COMMENT '用户ID',
                        role_id BIGINT NOT NULL COMMENT '角色ID',
                        create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                        UNIQUE KEY uk_user_role (user_id, role_id),
                        INDEX idx_user_id (user_id),
                        INDEX idx_role_id (role_id)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表'
                    """;
            stmt.executeUpdate(createUserRoleTable);
            System.out.println("✅ 表 sys_user_role 创建成功");

            System.out.println();
            System.out.println("========================================");
            System.out.println("🎉 数据库初始化完成!");
            System.out.println("========================================");

        } catch (Exception e) {
            System.err.println();
            System.err.println("========================================");
            System.err.println("❌ 数据库初始化失败!");
            System.err.println("========================================");
            System.err.println("错误信息: " + e.getMessage());
            System.err.println();
            System.err.println("请检查:");
            System.err.println("1. MySQL 服务是否已启动");
            System.err.println("2. 端口 " + PORT + " 是否正确");
            System.err.println("3. 用户名和密码是否正确");
            System.err.println("4. 是否有创建数据库的权限");
            System.err.println("========================================");
            e.printStackTrace();
            System.exit(1);
        }
    }
}
