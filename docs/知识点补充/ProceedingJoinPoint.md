# ProceedingJoinPoint

> 所属领域：Spring AOP
> 文档类型：知识点补充
> 适合阶段：第 3 阶段（掌握通知类型）

---

## 它是什么

`ProceedingJoinPoint` 是 Spring AOP 里专门给 `@Around` 通知用的一个接口。

大白话：它代表"当前被切面拦截的那个方法"，你通过它来控制那个方法的执行。

---

## 它和 JoinPoint 的关系

`ProceedingJoinPoint` 是 `JoinPoint` 的子接口，继承了 `JoinPoint` 的所有能力，并额外增加了一个最关键的方法：**`proceed()`**。

| 接口 | 能获取方法信息 | 能执行目标方法 | 用在哪种通知 |
|---|---|---|---|
| `JoinPoint` | ✓ | ✗ | `@Before` / `@After` / `@AfterReturning` / `@AfterThrowing` |
| `ProceedingJoinPoint` | ✓ | ✓（通过 `proceed()`）| 只用于 `@Around` |

---

## 核心方法一览

### `proceed()` —— 最重要的方法

```java
Object result = joinPoint.proceed();
```

**作用**：执行目标方法（就是被切面拦截的那个业务方法），并返回它的返回值。

**关键规则**：
- `@Around` 通知里**必须调用** `proceed()`，否则目标方法永远不会执行
- 它的返回值就是目标方法的返回值，你必须把它 `return` 出去，否则调用方拿不到结果

```java
@Around("execution(* com.cl0.aop_demo.service.*.*(..))")
public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
    // 目标方法执行前的逻辑
    System.out.println("方法执行前");

    Object result = joinPoint.proceed(); // ← 执行目标方法

    // 目标方法执行后的逻辑
    System.out.println("方法执行后");

    return result; // ← 必须返回，否则调用方收到 null
}
```

### `proceed(Object[] args)` —— 带参数版本

```java
Object result = joinPoint.proceed(new Object[]{newArg});
```

**作用**：用你提供的参数去执行目标方法，而不是原来的入参。可以用来修改入参。（进阶用法，初学阶段了解即可）

---

### 从 JoinPoint 继承来的常用方法

```java
// 获取方法名
String methodName = joinPoint.getSignature().getName();

// 获取入参列表（数组）
Object[] args = joinPoint.getArgs();

// 获取目标对象（被代理的原始对象）
Object target = joinPoint.getTarget();

// 获取类名
String className = joinPoint.getSignature().getDeclaringTypeName();
```

---

## 典型用法：耗时监控

```java
@Around("execution(* com.cl0.aop_demo.service.*.*(..))")
public Object recordTiming(ProceedingJoinPoint joinPoint) throws Throwable {
    String methodName = joinPoint.getSignature().getName();
    long start = System.currentTimeMillis();

    Object result = joinPoint.proceed();           // 执行目标方法

    long cost = System.currentTimeMillis() - start;
    System.out.println("[TIMING] " + methodName + " 耗时：" + cost + "ms");

    return result;
}
```

---

## 典型用法：异常捕获

```java
@Around("execution(* com.cl0.aop_demo.service.*.*(..))")
public Object handleException(ProceedingJoinPoint joinPoint) throws Throwable {
    try {
        return joinPoint.proceed();
    } catch (Exception e) {
        System.out.println("[ERROR] " + joinPoint.getSignature().getName() + " 抛出异常：" + e.getMessage());
        throw e; // 捕获后记得重新抛出，否则上层感知不到异常
    }
}
```

---

## 典型用法：权限拦截（不调用 proceed）

```java
@Around("execution(* com.cl0.aop_demo.service.*.*(..))")
public Object checkPermission(ProceedingJoinPoint joinPoint) throws Throwable {
    boolean hasPermission = false; // 假设权限检查结果

    if (!hasPermission) {
        // 直接返回，不调用 proceed()，目标方法不会执行
        return "无权限";
    }

    return joinPoint.proceed();
}
```

---

## 为什么方法签名要 throws Throwable

`proceed()` 声明会抛出 `Throwable`（所有异常的父类），所以你的 `@Around` 方法必须声明 `throws Throwable`。

如果你只写 `throws Exception`，编译器会报错，因为 `Throwable` 的范围比 `Exception` 更大（还包括 `Error`）。

---

## 一句话记住它

> `ProceedingJoinPoint` = `JoinPoint` + `proceed()` 方法。
> `proceed()` 是开关：调用它，目标方法才执行；不调用，目标方法被拦截。
