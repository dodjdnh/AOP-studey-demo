<div align="center">
  <h1>AOP Study Demo</h1>
  <p><strong>用可运行的 Spring Boot 示例理解面向切面编程</strong></p>
  <p>日志切面 · 权限切面 · 耗时统计 · 事务传播</p>
  <p>
    <img src="https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java 17" />
    <img src="https://img.shields.io/badge/Spring%20Boot-3.x-6DB33F?style=flat-square&logo=springboot&logoColor=white" alt="Spring Boot" />
    <img src="https://img.shields.io/badge/Spring%20AOP-6DB33F?style=flat-square&logo=spring&logoColor=white" alt="Spring AOP" />
    <img src="https://img.shields.io/badge/Maven-Wrapper-C71A36?style=flat-square&logo=apachemaven&logoColor=white" alt="Maven Wrapper" />
  </p>
</div>

> 一个面向学习的最小 Spring AOP 工程。每个主题都落在可以启动、观察和测试的代码上，适合配合 docs/ 中的笔记逐步阅读。

## 学习主线

| 主题 | 你可以观察到什么 |
| --- | --- |
| 日志切面 | 在不侵入业务方法的情况下统一记录调用信息 |
| 权限切面 | 在进入业务逻辑前拦截并执行访问控制 |
| 耗时统计 | 统一测量方法执行时间，比较不同实现的开销 |
| 事务传播 | 通过真实调用链观察事务边界和传播行为 |

## 仓库结构

~~~text
.
├── aop-demo/     # Spring Boot 示例项目
├── docs/         # AOP 学习笔记和阶段总结
└── README.md
~~~

## 技术栈

- Java 17
- Spring Boot 3
- Spring AOP
- Spring Data JPA
- MySQL
- Maven Wrapper

## 快速开始

### 1. 准备数据库

~~~sql
CREATE DATABASE aop_demo DEFAULT CHARACTER SET utf8mb4;
~~~

默认连接本机的 aop_demo 数据库。密码通过环境变量提供：

~~~powershell
$env:DB_PASSWORD="你的数据库密码"
~~~

如需自定义地址或用户名：

~~~powershell
$env:DB_URL="jdbc:mysql://localhost:3306/aop_demo?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="你的数据库密码"
~~~

### 2. 启动应用

~~~powershell
cd aop-demo
.\mvnw.cmd spring-boot:run
~~~

### 3. 运行测试

~~~powershell
cd aop-demo
.\mvnw.cmd test
~~~

## 阅读顺序

建议先从 [docs/](./docs/) 的阶段总结开始，再进入 [aop-demo/](./aop-demo/) 对照切面、服务和配置代码。

本项目使用 Spring Boot 3，需要 JDK 17 或更高版本。它是学习示例，不应直接把演示配置和数据库策略照搬到生产环境。
