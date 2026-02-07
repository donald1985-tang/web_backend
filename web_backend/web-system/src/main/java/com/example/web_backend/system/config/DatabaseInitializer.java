package com.example.web_backend.system.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

/**
 * 数据库初始化器
 * 在应用启动时检查并创建数据库和完整的 RBAC 表结构
 */
@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {
        String host = "localhost";
        int port = 33060;
        String username = "root";
        String password = "12345678";
        String databaseName = "web_backend_db";

        String url = String.format(
                "jdbc:mysql://%s:%d/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai",
                host, port);

        try (Connection conn = DriverManager.getConnection(url, username, password);
                Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(String.format(
                    "CREATE DATABASE IF NOT EXISTS %s CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci", databaseName));
            stmt.executeUpdate("USE " + databaseName);

            // 1. Sys User
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS sys_user (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                        username VARCHAR(50) NOT NULL UNIQUE,
                        password VARCHAR(100) NOT NULL,
                        nickname VARCHAR(50),
                        email VARCHAR(100),
                        phone VARCHAR(20),
                        status TINYINT DEFAULT 1,
                        create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                        update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        INDEX idx_username (username)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
                    """);

            // 2. Sys Role
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS sys_role (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                        role_name VARCHAR(50) NOT NULL,
                        role_code VARCHAR(50) NOT NULL UNIQUE,
                        role_sort INT DEFAULT 0,
                        data_scope TINYINT DEFAULT 1,
                        description VARCHAR(500),
                        status TINYINT DEFAULT 1,
                        deleted TINYINT DEFAULT 0,
                        create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                        update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        create_by VARCHAR(50),
                        update_by VARCHAR(50),
                        remark VARCHAR(500)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
                    """);

            // 3. Sys Menu
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS sys_menu (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                        parent_id BIGINT DEFAULT 0,
                        menu_name VARCHAR(50) NOT NULL,
                        menu_type TINYINT NOT NULL COMMENT '1-目录,2-菜单,3-按钮',
                        path VARCHAR(200),
                        component VARCHAR(255),
                        perms VARCHAR(100),
                        icon VARCHAR(100),
                        menu_sort INT DEFAULT 0,
                        status TINYINT DEFAULT 1,
                        deleted TINYINT DEFAULT 0,
                        create_time DATETIME DEFAULT CURRENT_TIMESTAMP
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
                    """);

            // 4. Sys Api
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS sys_api (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                        api_name VARCHAR(100) NOT NULL,
                        api_path VARCHAR(255) NOT NULL,
                        api_method VARCHAR(10) NOT NULL,
                        api_group VARCHAR(50),
                        status TINYINT DEFAULT 1,
                        deleted TINYINT DEFAULT 0,
                        create_time DATETIME DEFAULT CURRENT_TIMESTAMP
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
                    """);

            // 5. Sys Log
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS sys_log (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                        title VARCHAR(50),
                        business_type VARCHAR(20),
                        method VARCHAR(100),
                        request_method VARCHAR(10),
                        operator_type VARCHAR(20),
                        oper_name VARCHAR(50),
                        dept_name VARCHAR(50),
                        oper_url VARCHAR(255),
                        oper_ip VARCHAR(128),
                        oper_location VARCHAR(255),
                        oper_param TEXT,
                        json_result TEXT,
                        status TINYINT DEFAULT 0,
                        error_msg TEXT,
                        cost_time DATETIME,
                        oper_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                        INDEX idx_oper_time (oper_time)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
                    """);

            // 6. Relations
            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS sys_user_role (id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT, role_id BIGINT, create_time DATETIME DEFAULT CURRENT_TIMESTAMP, UNIQUE KEY(user_id, role_id)) ENGINE=InnoDB;");
            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS sys_role_menu (id BIGINT PRIMARY KEY AUTO_INCREMENT, role_id BIGINT, menu_id BIGINT, create_time DATETIME DEFAULT CURRENT_TIMESTAMP, UNIQUE KEY(role_id, menu_id)) ENGINE=InnoDB;");
            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS sys_role_api (id BIGINT PRIMARY KEY AUTO_INCREMENT, role_id BIGINT, api_id BIGINT, create_time DATETIME DEFAULT CURRENT_TIMESTAMP, UNIQUE KEY(role_id, api_id)) ENGINE=InnoDB;");

            // 逐个添加缺失列，捕获异常以忽略已存在的列错误
            addColumn(stmt, "sys_role", "data_scope", "TINYINT DEFAULT 1");
            addColumn(stmt, "sys_role", "description", "VARCHAR(500)");
            addColumn(stmt, "sys_role", "create_by", "VARCHAR(50)");
            addColumn(stmt, "sys_role", "update_by", "VARCHAR(50)");
            addColumn(stmt, "sys_user_role", "create_time", "DATETIME DEFAULT CURRENT_TIMESTAMP");
            addColumn(stmt, "sys_role_menu", "create_time", "DATETIME DEFAULT CURRENT_TIMESTAMP");
            addColumn(stmt, "sys_role_api", "create_time", "DATETIME DEFAULT CURRENT_TIMESTAMP");

            System.out.println("🎉 RBAC 数据库结构初始化完成!");

        } catch (Exception e) {
            System.err.println("❌ 数据库初始化失败: " + e.getMessage());
            throw e;
        }
    }

    private void addColumn(Statement stmt, String tableName, String columnName, String definition) {
        try {
            stmt.executeUpdate(String.format("ALTER TABLE %s ADD COLUMN %s %s", tableName, columnName, definition));
        } catch (Exception e) {
            // 忽略列已存在的错误 (Error 1060)
            if (!e.getMessage().contains("Duplicate column")) {
                System.out.println("⚠️ 添加列 " + tableName + "." + columnName + " 时出错: " + e.getMessage());
            }
        }
    }
}
