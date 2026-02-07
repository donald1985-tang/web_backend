# MyBatis-Plus + Lombok 使用指南

## 项目改造完成

项目已成功从 JPA 迁移到 **MyBatis-Plus**,并集成了 **Lombok**。

## 技术栈

- **Spring Boot**: 3.2.2
- **MyBatis-Plus**: 3.5.5
- **Lombok**: 自动生成 getter/setter/构造函数等
- **MySQL**: 8.0+

## 项目结构

```
web-system/
├── src/main/java/com/example/web_base/system/
│   ├── WebBaseSystemApplication.java    # 启动类
│   ├── config/
│   │   ├── DatabaseInitializer.java     # 数据库初始化
│   │   └── MybatisPlusConfig.java       # MyBatis-Plus配置
│   ├── entity/                          # 实体类
│   │   ├── SysUser.java                 # 用户实体
│   │   ├── SysRole.java                 # 角色实体
│   │   └── SysUserRole.java             # 用户角色关联
│   ├── mapper/                          # Mapper接口
│   │   ├── SysUserMapper.java
│   │   ├── SysRoleMapper.java
│   │   └── SysUserRoleMapper.java
│   ├── service/                         # 服务接口
│   │   ├── ISysUserService.java
│   │   └── ISysRoleService.java
│   ├── service/impl/                    # 服务实现
│   │   ├── SysUserServiceImpl.java
│   │   └── SysRoleServiceImpl.java
│   └── controller/                      # 控制器
│       ├── SystemController.java        # 系统健康检查
│       └── SysUserController.java       # 用户管理
└── src/main/resources/
    ├── application.yml                  # 配置文件
    ├── init.sql                         # SQL初始化脚本
    └── mapper/                          # Mapper XML文件目录
```

## 核心特性

### 1. Lombok 注解

所有实体类使用 Lombok 简化代码:

```java
@Data                              // 自动生成 getter/setter/toString/equals/hashCode
@EqualsAndHashCode(callSuper = false)  // equals 和 hashCode 方法
@TableName("sys_user")             // 指定表名
public class SysUser implements Serializable {
    @TableId(value = "id", type = IdType.AUTO)  // 主键自增
    private Long id;
    
    private String username;
    
    @TableLogic                    // 逻辑删除字段
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)  // 插入时自动填充
    private LocalDateTime createTime;
}
```

### 2. MyBatis-Plus 功能

#### 基础 CRUD (无需写 SQL)

```java
// 查询
SysUser user = userService.getById(1L);
List<SysUser> list = userService.list();

// 条件查询
LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
wrapper.eq(SysUser::getUsername, "admin")
       .eq(SysUser::getStatus, 1);
List<SysUser> users = userService.list(wrapper);

// 分页查询
Page<SysUser> page = new Page<>(1, 10);
Page<SysUser> result = userService.page(page, wrapper);

// 新增
SysUser user = new SysUser();
user.setUsername("test");
userService.save(user);

// 更新
user.setNickname("测试用户");
userService.updateById(user);

// 删除 (逻辑删除)
userService.removeById(1L);
```

#### 自动填充

配置了自动填充处理器,创建和更新时间会自动设置:

```java
@TableField(fill = FieldFill.INSERT)
private LocalDateTime createTime;

@TableField(fill = FieldFill.INSERT_UPDATE)
private LocalDateTime updateTime;
```

#### 逻辑删除

使用 `@TableLogic` 注解,删除操作会自动转为更新 deleted 字段:

```java
@TableLogic
private Integer deleted;  // 0-未删除, 1-已删除
```

### 3. 分页插件

已配置分页插件,支持物理分页:

```java
Page<SysUser> page = new Page<>(current, size);
Page<SysUser> result = userService.page(page, wrapper);
```

## API 接口

### 用户管理接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/system/user/page` | 分页查询用户 |
| GET | `/api/system/user/{id}` | 根据ID查询用户 |
| GET | `/api/system/user/username/{username}` | 根据用户名查询 |
| POST | `/api/system/user` | 新增用户 |
| PUT | `/api/system/user/{id}` | 更新用户 |
| DELETE | `/api/system/user/{id}` | 删除用户(逻辑删除) |

### 系统接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/system/health` | 健康检查 |
| GET | `/api/system/info` | 系统信息 |

## 使用示例

### 1. 分页查询用户

```bash
curl "http://localhost:8080/api/system/user/page?current=1&size=10&username=admin&status=1"
```

响应:
```json
{
  "records": [...],
  "total": 100,
  "current": 1,
  "size": 10,
  "pages": 10
}
```

### 2. 新增用户

```bash
curl -X POST http://localhost:8080/api/system/user \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "123456",
    "nickname": "测试用户",
    "email": "test@example.com",
    "phone": "13800138000",
    "status": 1
  }'
```

### 3. 更新用户

```bash
curl -X PUT http://localhost:8080/api/system/user/1 \
  -H "Content-Type: application/json" \
  -d '{
    "nickname": "新昵称",
    "email": "newemail@example.com"
  }'
```

### 4. 删除用户 (逻辑删除)

```bash
curl -X DELETE http://localhost:8080/api/system/user/1
```

## 配置说明

### application.yml

```yaml
mybatis-plus:
  # Mapper XML 文件位置
  mapper-locations: classpath:mapper/**/*.xml
  # 实体类包路径
  type-aliases-package: com.example.web_base.system.entity
  global-config:
    db-config:
      # 主键类型: AUTO-数据库自增
      id-type: AUTO
      # 逻辑删除配置
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0
  configuration:
    # 驼峰命名转换
    map-underscore-to-camel-case: true
    # SQL日志输出
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
```

## 数据库表结构

### sys_user (用户表)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键,自增 |
| username | VARCHAR(50) | 用户名,唯一 |
| password | VARCHAR(100) | 密码 |
| nickname | VARCHAR(50) | 昵称 |
| email | VARCHAR(100) | 邮箱 |
| phone | VARCHAR(20) | 手机号 |
| status | TINYINT | 状态: 0-禁用, 1-启用 |
| deleted | TINYINT | 逻辑删除: 0-未删除, 1-已删除 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

### sys_role (角色表)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键,自增 |
| role_name | VARCHAR(50) | 角色名称,唯一 |
| role_code | VARCHAR(50) | 角色编码,唯一 |
| description | VARCHAR(200) | 角色描述 |
| status | TINYINT | 状态: 0-禁用, 1-启用 |
| deleted | TINYINT | 逻辑删除: 0-未删除, 1-已删除 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

### sys_user_role (用户角色关联表)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键,自增 |
| user_id | BIGINT | 用户ID |
| role_id | BIGINT | 角色ID |
| create_time | DATETIME | 创建时间 |

## 开发建议

### 1. 新增实体类

```java
@Data
@TableName("table_name")
public class YourEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
```

### 2. 新增 Mapper

```java
@Mapper
public interface YourMapper extends BaseMapper<YourEntity> {
    // 自定义方法
}
```

### 3. 新增 Service

```java
public interface IYourService extends IService<YourEntity> {
    // 自定义方法
}

@Service
public class YourServiceImpl extends ServiceImpl<YourMapper, YourEntity> 
    implements IYourService {
    // 实现自定义方法
}
```

### 4. 使用 Lombok 注解

- `@Data`: 生成 getter/setter/toString/equals/hashCode
- `@NoArgsConstructor`: 无参构造函数
- `@AllArgsConstructor`: 全参构造函数
- `@Builder`: 建造者模式
- `@Slf4j`: 日志对象
- `@RequiredArgsConstructor`: 为 final 字段生成构造函数(用于依赖注入)

## 常见问题

### Q: Lombok 注解不生效?
**A:** 确保 IDE 安装了 Lombok 插件:
- IDEA: Settings → Plugins → 搜索 "Lombok" → 安装
- 启用注解处理: Settings → Build → Compiler → Annotation Processors → Enable annotation processing

### Q: MyBatis-Plus 找不到 Mapper?
**A:** 检查:
1. `@MapperScan("com.example.web_base.system.mapper")` 是否配置
2. Mapper 接口是否有 `@Mapper` 注解
3. 包路径是否正确

### Q: 逻辑删除不生效?
**A:** 确保:
1. 实体类有 `@TableLogic` 注解
2. 数据库表有 `deleted` 字段
3. application.yml 中配置了逻辑删除

## 下一步

1. 在 Navicat 中执行 `init.sql` 创建数据库和表
2. 启动应用测试接口
3. 根据业务需求添加更多实体和接口
