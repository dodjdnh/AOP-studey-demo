# AOP 学习项目

这是一个基于 Spring Boot 的 AOP 学习项目，包含日志切面、权限切面、耗时统计切面和事务传播示例。

## 项目结构

- `aop-demo/`：Spring Boot 示例项目
- `docs/`：AOP 学习笔记和阶段总结

## 技术栈

- Java 17
- Spring Boot
- Spring AOP
- Spring Data JPA
- MySQL

## 启动前准备

创建 MySQL 数据库：

```sql
CREATE DATABASE aop_demo DEFAULT CHARACTER SET utf8mb4;
```

配置数据库连接。默认连接本机 `aop_demo` 数据库，用户名为 `root`，密码从环境变量读取：

```powershell
$env:DB_PASSWORD="你的数据库密码"
```

如需自定义数据库地址或用户名：

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/aop_demo?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="你的数据库密码"
```

## 运行项目

```powershell
cd aop-demo
.\mvnw.cmd spring-boot:run
```

## 运行测试

```powershell
cd aop-demo
.\mvnw.cmd test
```

注意：本项目使用 Spring Boot 3，需要 JDK 17 或更高版本。
