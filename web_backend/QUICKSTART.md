# 快速开始指南

## 数据库创建方法

由于您的系统可能没有安装 MySQL 命令行工具,我提供了三种创建数据库的方法:

### 方法一: 使用 Spring Boot 应用自动创建 (推荐)

当您启动 Spring Boot 应用时,`DatabaseInitializer` 会自动创建数据库和表。

**前提条件:**
- 确保 MySQL 服务已启动
- 确保端口 33060 可访问
- 确保用户名 root 和密码 12345678 正确

**步骤:**
```bash
# 如果已安装 Java,直接运行
cd /Users/tang/workspace/web_base
./mvnw spring-boot:run -pl web-system
```

应用启动时会自动:
1. 连接到 MySQL 服务器
2. 创建数据库 `web_backend_db`
3. 创建所有必需的表
4. 启动 Web 服务

### 方法二: 使用独立 Java 工具创建

如果您只想创建数据库而不启动整个应用:

```bash
cd /Users/tang/workspace/web_base
./mvnw compile exec:java -pl web-system -Dexec.mainClass="com.example.web_base.system.util.CreateDatabase"
```

### 方法三: 使用 Shell 脚本 (需要 MySQL 客户端)

如果您已安装 MySQL 客户端:

```bash
cd /Users/tang/workspace/web_base
./init-database.sh
```

如果没有安装,可以通过 Homebrew 安装:
```bash
brew install mysql-client
```

### 方法四: 手动使用 MySQL 客户端

如果您有其他 MySQL 客户端工具(如 MySQL Workbench, DBeaver, Navicat 等):

1. 连接到 MySQL 服务器:
   - 主机: localhost
   - 端口: 33060
   - 用户名: root
   - 密码: 12345678

2. 执行以下 SQL:
```sql
CREATE DATABASE IF NOT EXISTS web_backend_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. 或者直接导入 `web-system/src/main/resources/init.sql` 文件

## 验证数据库创建

创建成功后,您应该能看到:
- 数据库: `web_backend_db`
- 表: `sys_user`, `sys_role`, `sys_user_role`

## 常见问题

### Q: 端口 33060 连接失败
**A:** 33060 是 MySQL X Protocol 端口。如果连接失败,请尝试:
1. 检查 MySQL 是否启动: `brew services list | grep mysql`
2. 确认端口是否正确,标准 MySQL 端口是 3306
3. 修改 `web-system/src/main/resources/application.yml` 中的端口配置

### Q: 没有安装 Java
**A:** 安装 Java:
```bash
brew install openjdk@17
```

### Q: Maven 命令失败
**A:** 项目自带 Maven Wrapper,使用 `./mvnw` 即可,无需单独安装 Maven

### Q: 密码错误
**A:** 修改以下文件中的密码:
- `web-system/src/main/resources/application.yml`
- `web-system/src/main/java/com/example/web_base/system/config/DatabaseInitializer.java`
- `web-system/src/main/java/com/example/web_base/system/util/CreateDatabase.java`
- `init-database.sh`

## 下一步

数据库创建成功后,您可以:
1. 启动应用: `./mvnw spring-boot:run -pl web-system`
2. 访问健康检查: http://localhost:8080/api/system/health
3. 查看系统信息: http://localhost:8080/api/system/info
