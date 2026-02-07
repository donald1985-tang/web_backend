---
name: env_keeper
description: 记录项目特定的环境配置（JDK路径、数据库状态、启动命令），避免重复探测和安装尝试。
---

# 项目环境管家 (Environment Keeper)

该技能旨在记录当前工作区的特定环境配置，避免 AI 助手在每次会话中重复进行探测（如查找 JDK、尝试连接不可用的 MySQL 等）。

## 核心环境信息

### 1. Java / JDK 指令
- **确定的 JDK 路径**: `/usr/local/opt/openjdk@17/bin/java`
- **环境变量要求**: 在运行任何 `mvnw` 或 `java` 命令前，必须执行：
  ```bash
  export PATH="/usr/local/opt/openjdk@17/bin:$PATH"
  ```
- **Java 版本**: OpenJDK 17 (Homebrew 安装)

### 2. 数据库与中间件
- **默认配置**: `application.yml` 中默认配置的是 MySQL (33060) 和 Redis (6379)。
- **实际限制**: 
    - 本地 MySQL 和 Redis 服务经常**未启动**或**不可用**。
    - 不要尝试安装 MySQL 或 Redis 服务。
- **推荐策略**:
    - **开发/测试**: 使用 **H2 内存数据库** 并**禁用 Redis**。
    - 修改 `pom.xml` 加入 H2 依赖。
    - 修改 `application.yml` 使用 `jdbc:h2:mem:web_backend_db`。
    - 禁用 Redis 仓库: `spring.data.redis.repositories.enabled=false`。

### 3. 项目结构与模块
- **主项目**: `web_backend`
- **子模块**:
    - `web-system`: 包含 Web 容器和主要启动类 `WebBaseBackendApplication`。
    - `web-workflow`: 工作流核心逻辑。
    - `web-common`: 通用工具类。

## 操作指南

### 启动应用
使用以下组合命令以确保 JDK 正确且在后台运行：
```bash
export PATH="/usr/local/opt/openjdk@17/bin:$PATH" && ./mvnw spring-boot:run -f web-system/pom.xml > app.log 2>&1 & echo $! > app.pid
```

### 环境修复
如果遇到 `Communications link failure`，说明 MySQL 未启动。立即采用 H2 方案，不要尝试启动 MySQL。

### 流程测试
涉及流程测试，返回审核记录和流转记录以表格形式呈现给出来
