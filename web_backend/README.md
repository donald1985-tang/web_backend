# Web Base 多模块项目

这是一个基于 Spring Boot 的多模块项目,包含基础模块、系统模块和工作流模块。

## 项目结构

```
web_base/
├── pom.xml                    # 父POM文件
├── web-common/                # 基础模块
│   ├── pom.xml
│   └── src/main/java/com/example/web_base/common/
├── web-system/                # 系统模块
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/example/web_base/system/
│       │   │   ├── WebBaseSystemApplication.java
│       │   │   ├── config/
│       │   │   │   └── DatabaseInitializer.java
│       │   │   └── controller/
│       │   │       └── SystemController.java
│       │   └── resources/
│       │       ├── application.yml
│       │       └── init.sql
└── web-workflow/              # 工作流模块
    ├── pom.xml
    └── src/main/java/com/example/web_base/workflow/
```

## 模块说明

### 1. web-common (基础模块)
- 存放公共工具类、常量、枚举等
- 被其他模块依赖

### 2. web-system (系统模块)
- 系统管理相关功能
- 用户管理、角色管理等
- 包含数据库配置和初始化

### 3. web-workflow (工作流模块)
- 工作流相关功能
- 依赖 web-common 模块

## 数据库配置

### 数据库信息
- **主机**: localhost
- **端口**: 33060
- **数据库名**: web_backend_db
- **用户名**: root
- **密码**: 12345678

### 数据库表
项目启动时会自动创建以下表:
- `sys_user` - 系统用户表
- `sys_role` - 系统角色表
- `sys_user_role` - 用户角色关联表

## 运行项目

### 前置条件
1. 安装 JDK 17 或更高版本
2. 安装 Maven 3.6+
3. 安装并启动 MySQL 数据库(端口33060)

### 启动步骤

1. **编译项目**
```bash
./mvnw clean install
```

2. **运行系统模块**
```bash
cd web-system
../mvnw spring-boot:run
```

或者直接运行:
```bash
./mvnw spring-boot:run -pl web-system
```

3. **访问测试接口**
- 健康检查: http://localhost:8080/api/system/health
- 系统信息: http://localhost:8080/api/system/info

## API 接口

### 系统健康检查
```
GET /api/system/health
```
响应示例:
```json
{
  "status": "UP",
  "message": "系统运行正常",
  "timestamp": "2026-02-01T09:40:00",
  "module": "web-system"
}
```

### 系统信息
```
GET /api/system/info
```
响应示例:
```json
{
  "application": "web_base",
  "version": "0.0.1-SNAPSHOT",
  "modules": ["web-common", "web-system", "web-workflow"],
  "database": "web_backend_db"
}
```

## 技术栈

- **Spring Boot**: 3.2.2
- **Java**: 17
- **数据库**: MySQL 8.0+
- **ORM**: Spring Data JPA + MyBatis
- **构建工具**: Maven

## 注意事项

1. 首次运行前请确保 MySQL 数据库已启动
2. 应用启动时会自动创建数据库和表
3. 如果遇到数据库连接问题,请检查 `web-system/src/main/resources/application.yml` 中的配置

## 开发指南

### 添加新模块
1. 在根目录创建新模块文件夹
2. 创建模块的 pom.xml,设置 parent 为 web_base
3. 在根 pom.xml 的 `<modules>` 中添加新模块
4. 执行 `./mvnw clean install` 重新构建

### 模块间依赖
- 其他模块可以依赖 web-common
- 避免循环依赖
- 在模块的 pom.xml 中添加依赖关系
