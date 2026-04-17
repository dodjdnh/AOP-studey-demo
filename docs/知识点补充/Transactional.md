# @Transactional 知识点文档

> 所属项目：aop-demo
> 文档类型：知识点补充
> 关联阶段：@Transactional 进阶学习

---

## 1. 这个知识点是什么

**大白话**：`@Transactional` 是一个注解，加在方法上后，Spring 会自动帮你管理数据库事务——方法全部成功就提交，中途抛异常就全部回滚（撤销），你的业务代码里完全不需要写任何事务管理代码。

**它解决什么问题**：多个数据库操作要么全部成功、要么全部撤销。没有事务时，操作做了一半出错，数据库就处于不一致状态（比如钱扣了但对方没收到）。

**底层是什么**：就是 AOP 切面。Spring 看到 `@Transactional` 就自动套一个环绕通知，伪代码如下：

```java
@Around("@annotation(Transactional)")
public Object manageTransaction(ProceedingJoinPoint joinPoint) throws Throwable {
    begin();  // 开启事务
    try {
        Object result = joinPoint.proceed();  // 执行业务方法
        commit();   // 成功 → 提交
        return result;
    } catch (RuntimeException e) {
        rollback(); // 失败 → 回滚
        throw e;
    }
}
```

---

## 2. 核心参数

### rollbackFor —— 哪些异常触发回滚

默认只回滚 `RuntimeException`（非受检异常）。受检异常（`Exception`、`IOException` 等）默认**不回滚**。

```java
// 让所有异常都触发回滚（实际项目里推荐这样写）
@Transactional(rollbackFor = Exception.class)
public void createUser(User user) throws Exception { ... }
```

### propagation —— 传播行为

控制"当前方法的事务和外层事务是什么关系"。

| 常用值 | 含义 | 典型场景 |
|---|---|---|
| `REQUIRED`（默认） | 有外层事务就加入，没有就新建 | 绝大多数业务方法 |
| `REQUIRES_NEW` | 不管外层有没有事务，都新开一个独立事务 | 无论主操作成败都必须保存的操作（如日志、审计） |

```java
// 主操作失败回滚，但日志独立提交不受影响
@Transactional(propagation = Propagation.REQUIRES_NEW)
public void saveLog(String message) { ... }
```

**关键陷阱**：传播行为依赖代理，自调用时完全失效。必须把需要独立事务的方法拆到另一个 Service 里，通过注入调用。

### isolation —— 隔离级别

控制并发场景下多个事务互相影响的程度。

| 级别 | 防脏读 | 防不可重复读 | 防幻读 |
|---|---|---|---|
| `READ_UNCOMMITTED` | ✗ | ✗ | ✗ |
| `READ_COMMITTED` | ✓ | ✗ | ✗ |
| `REPEATABLE_READ` | ✓ | ✓ | ✗ |
| `SERIALIZABLE` | ✓ | ✓ | ✓ |

MySQL 默认 `REPEATABLE_READ`，实际项目里极少手动修改。

---

## 3. 四大失效场景

### 失效一：自调用（最常见）

```java
public void batchCreate(List<User> users) {
    for (User user : users) {
        createUser(user);  // this 调用，绕过代理，@Transactional 不生效
    }
}

@Transactional
public void createUser(User user) { ... }
```

**修复**：把 `createUser` 拆到另一个 Service，注入后调用。

---

### 失效二：加在 private 方法上

```java
@Transactional  // 完全无效，代理看不到 private 方法
private void createUser(User user) { ... }
```

**修复**：改成 `public`。

---

### 失效三：异常被吞

```java
@Transactional
public void createUser(User user) {
    try {
        userRepository.save(user);
        throw new RuntimeException("出错");
    } catch (Exception e) {
        System.out.println("捕获异常");
        // 异常没有重新抛出，Spring 认为方法正常结束 → 提交，不回滚
    }
}
```

**修复**：catch 后重新 `throw e`，或手动标记回滚：`TransactionAspectSupport.currentTransactionStatus().setRollbackOnly()`。

---

### 失效四：受检异常不回滚

```java
@Transactional
public void createUser(User user) throws IOException {
    userRepository.save(user);
    throw new IOException("IO 异常");  // 默认不回滚
}
```

**修复**：`@Transactional(rollbackFor = Exception.class)`。

---

## 4. 在 demo 里的体现

| 方法 | 事务配置 | 验证了什么 |
|---|---|---|
| `createUserWithError` | `@Transactional` | 抛异常后 save 回滚，数据库无数据 |
| `createUserWithLog` | `@Transactional` | 主操作回滚，但 LogService.saveLog 独立提交 |
| `LogService.saveLog` | `@Transactional(propagation = REQUIRES_NEW)` | 独立事务，不受外层回滚影响 |

---

## 5. 一句话带走

> `@Transactional` 是 Spring 用 AOP 自动管理的事务——它失效的原因和切面失效完全一样（自调用、private、异常被吞）；`rollbackFor` 控制哪些异常回滚，`REQUIRES_NEW` 控制嵌套事务独立提交。
