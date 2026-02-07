---
description: 按照项目环境配置快速启动 Spring Boot 应用 (使用 JDK 17)
---

// turbo-all
1. 检查环境变量并启动应用
```bash
export PATH="/usr/local/opt/openjdk@17/bin:$PATH" && ./mvnw spring-boot:run -f web-system/pom.xml > app.log 2>&1 & echo $! > app.pid
```

2. 等待应用就绪并显示日志尾部
```bash
sleep 15 && tail -n 20 app.log
```

3. 检查应用是否成功启动
```bash
grep "Started WebBaseBackendApplication" app.log
```
