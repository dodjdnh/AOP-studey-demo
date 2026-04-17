请分析这个 Java 类，为这个类生成一份类级文档。


文档结构如下：

# [类名] 类文档

## 1. 类的职责
一句话说明：这个类只做一件什么事

## 2. 在项目中的位置
- 属于哪个模块 / 哪个包
- 被哪些类调用
- 依赖哪些其他类

## 3. 核心字段
| 字段名 | 类型 | 含义 |
|--------|------|------|
| xxx | String | ... |
（只列重要字段，不需要全部罗列）

## 4. 核心方法
每个 public 方法按以下格式说明：

### 方法名
- 作用：一句话
- 入参：参数名（类型）- 含义
- 出参：类型 - 含义
- 关键逻辑：内部做了哪几件事（不要贴代码，用文字描述）

## 5. 使用示例
其他类是怎么调用这个类的？
给一个最简单的调用示意（伪代码即可）

## 6. 新手注意事项
使用或理解这个类时，容易忽略或误解的地方

---
生成完毕后，按照 CLAUDE.md 中的映射规则保存文档。# RequirePermission 类 · 自定义注解文档

> 所属项目：aop-demo
> 分析类：`com.cl0.aop_demo.annotation.RequirePermission`
> 知识点：`@interface`——自定义注解
> 适合阶段：第 5 阶段（看懂真实项目里的 AOP）

---

## 1. 这个知识点是什么

**大白话**：自定义注解就是你自己造一个"标签"，贴在方法或类上，让框架或其他代码看到这个标签后做对应的处理。

你已经用过很多内置标签了：`@Service`、`@RestController`、`@Around`——这些都是别人造好的注解。`@interface` 是 Java 提供的语法，让你自己也能造这种标签。

**它在解决什么问题**：有些逻辑需要"精确标记某几个方法"，而不是"匹配某个包下所有方法"。自定义注解就是这个标记工具——加了注解的方法受影响，没加的完全不受影响。

**如果不用它，代码会变成什么样**：

```java
// 不用自定义注解，切面只能靠包名匹配，拦截一整个包
@Around("execution(* com.cl0.aop_demo.service.*.*(..))")
// 结果：UserService 里所有方法都被权限拦截，包括 getUser 这种不需要权限的方法

// 或者每个方法里手写权限检查——回到 AOP 出现之前的老问题
public void deleteUser(Long id) {
    if (!currentUser.hasRole("ADMIN")) throw new RuntimeException("无权限");
    userMap.remove(id);
}
```

自定义注解让你做到：**只有我主动贴了标签的方法，才受切面控制**。

---

## 2. 这个知识点为什么会出现在这个类里

`RequirePermission` 这个类的职责只有一件事：**定义一个可以贴在方法上的权限标签**。

它在项目里出现，是为了解决这个具体问题：

> `PermissionAspect` 需要知道"哪些方法需要权限控制、需要什么权限"。但切面不可能提前知道每个方法的权限需求——这个信息应该由写业务代码的人来标注。

所以流程是：
1. 你在 `deleteUser` 上贴 `@RequirePermission("ADMIN")`
2. `PermissionAspect` 看到这个标签，读出 `"ADMIN"`，做权限校验
3. 没贴标签的方法，切面完全忽略

**如果把自定义注解去掉**，`PermissionAspect` 就没有"信号"可读，只能改回用包名匹配所有方法——精确控制就没了。

---

## 3. 这个知识点在代码里的落点

### 代码位置 1：`public @interface RequirePermission`

- **出现在**：第 8 行，类声明处
- **它在这里做什么**：`@interface` 是 Java 声明注解的专用语法。写了这一行，`RequirePermission` 就成了一个可以贴在代码上的注解，而不是普通的类或接口。
- **如果没有它**：`RequirePermission` 就只是一个普通 Java 文件，没法用 `@RequirePermission(...)` 语法贴在方法上。

---

### 代码位置 2：`@Target(ElementType.METHOD)`

- **出现在**：第 5 行
- **它在这里做什么**：限定这个注解只能贴在**方法**上。如果有人想把 `@RequirePermission` 贴在类上或字段上，编译器直接报错。
- **如果没有它**：注解可以贴在任何地方（方法、类、字段都行），容易误用，也给切面增加处理复杂度。

---

### 代码位置 3：`@Retention(RetentionPolicy.RUNTIME)`

- **出现在**：第 6 行
- **它在这里做什么**：告诉 Java"这个注解要保留到运行时"。`PermissionAspect` 在程序运行时读取这个注解的内容（`"ADMIN"`），如果注解在运行时已经消失，切面就读不到任何东西。
- **如果没有它**（或改成 `CLASS`/`SOURCE`）：注解在编译后被丢弃，运行时 `PermissionAspect` 拿不到注解信息，权限校验完全失效，且不报任何错误——这是一个很隐蔽的 bug。

---

### 代码位置 4：`String value()`

- **出现在**：第 9 行，注解体内部
- **它在这里做什么**：定义注解携带的参数。`value()` 是参数名，`String` 是参数类型。贴注解时写的 `@RequirePermission("ADMIN")` 里的 `"ADMIN"` 就存在这里，切面通过 `requirePermission.value()` 读出来。
- **如果没有它**：注解就只是一个纯标记，没法携带"需要什么权限"这个信息，切面只能知道"这个方法需要权限"，但不知道需要哪种权限。

---

## 4. 从"代码现象"反推"知识点本质"

### 第一层：我眼睛能直接看到什么

- `@interface` 关键字——声明这是一个注解，不是普通类
- `@Target`、`@Retention`——贴在注解上的注解（叫元注解，即"描述注解的注解"）
- `String value()`——看起来像方法，实际上是注解的参数定义

### 第二层：它背后自动发生了什么

- Java 编译器看到 `@interface`，把这个文件处理成一种特殊的接口类型
- `@Retention(RUNTIME)` 让 JVM 在运行时把注解信息保存在字节码里，反射可以读到
- `PermissionAspect` 里的 `@Around("@annotation(requirePermission)")` 让 Spring 在运行时扫描方法上有没有 `@RequirePermission`，有的话把注解实例自动注入到切面方法的参数里

你写 `requirePermission.value()` 时，拿到的就是贴注解时写的那个字符串，Spring 全自动完成了这个传递过程。

### 第三层：它在工程上带来了什么好处

- **解耦**：权限规则（需要 ADMIN）写在业务方法旁边，切面逻辑写在 `PermissionAspect` 里，两者互不侵入
- **精确控制**：不是拦截一整个包，而是精确到每个方法，每个方法还能有自己的权限值
- **可扩展**：以后加新方法，只需要贴或不贴注解，不需要改切面代码
- **可读性**：看到 `@RequirePermission("ADMIN")`，立刻知道这个方法需要管理员权限，信息就在代码旁边

---

## 5. 如果我是初学者，我现在需要掌握到什么程度

### 必须现在掌握

- `@interface` 是声明注解的语法，不是普通接口
- `@Target(ElementType.METHOD)` 限定注解只能贴在方法上
- `@Retention(RetentionPolicy.RUNTIME)` 让注解在运行时可以被读到——**AOP 场景下这行不能省**
- `String value()` 是注解的参数，贴注解时括号里的值就存在这里

不懂这四点，你看 `PermissionAspect` 里的代码会完全不知道数据从哪来。

### 现在知道即可

- `ElementType` 还有其他值：`TYPE`（类）、`FIELD`（字段）、`PARAMETER`（参数）等——知道有这些选项就够，用到时查文档
- `RetentionPolicy` 还有 `SOURCE`（源码级，编译后丢弃）和 `CLASS`（字节码级，运行时丢弃）——知道 AOP 必须用 `RUNTIME` 就够

### 可以以后再学

- Java 反射机制的底层原理（注解是怎么被读取的）
- 注解处理器（APT）：编译期处理注解生成代码，Lombok 就是这样实现的
- 注解的继承与组合（Spring 的复合注解，比如 `@SpringBootApplication` 是多个注解合并的）

---

## 6. 最小化示例

```java
import java.lang.annotation.*;

// 第一步：定义注解
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Log {
    String level() default "INFO";  // 带默认值的参数
}

// 第二步：使用注解
public class OrderService {
    @Log(level = "DEBUG")
    public void createOrder() { }

    @Log   // 不传参数时使用默认值 "INFO"
    public void deleteOrder() { }
}
```

**这段例子在演示什么**：用 `@interface` 声明一个带参数的注解，然后贴在方法上——注解本身只是定义标签和它能携带的信息，真正读取和处理标签的逻辑在别处（比如切面）。

---

## 7. 在这个项目里，我后续还会在哪里再次遇到它

**`PermissionAspect.java`**——这是直接消费这个注解的地方。重点看：
- `@Around("@annotation(requirePermission)")` 中的 `@annotation(...)` 语法，这是切点表达式里专门用来匹配注解的写法
- 方法参数 `RequirePermission requirePermission`，Spring 自动把注解实例注入进来
- `requirePermission.value()` 读取注解携带的权限值

**`UserService.java`**——贴注解的地方。以后每次给方法加权限控制，都是在这里加 `@RequirePermission("xxx")`。

**规律**：以后在项目里，凡是看到 `@interface` 定义的文件，去找谁在"消费"它——要么是切面（`@annotation(...)`），要么是 Spring 的某个处理器，要么是通过反射手动读取。

---

## 8. 新手最容易误解的地方

**误区 1：`@interface` 是接口**
- 表面上看起来像：`interface` 前面多了个 `@`，像是某种特殊接口
- 实际上它是：声明注解的专用语法，和普通接口完全是两件事
- 为什么初学者容易误会：名字里有 `interface` 这个词
- 正确理解方式：把 `@interface` 整体看成一个关键字，意思是"我在定义一个注解"

---

**误区 2：注解本身会自动执行逻辑**
- 表面上看起来像：贴了 `@RequirePermission("ADMIN")` 之后，权限校验就自动生效了
- 实际上它是：注解只是一个标签，本身不执行任何逻辑。真正做权限校验的是 `PermissionAspect`，它主动去读注解、做判断
- 为什么初学者容易误会：用 `@Transactional`、`@Autowired` 时感觉注解"自己有魔法"
- 正确理解方式：注解 = 标签，切面/框架 = 看到标签后做事的人。两者缺一不可

---

**误区 3：忘了写 `@Retention(RetentionPolicy.RUNTIME)` 但感觉没问题**
- 表面上看起来像：不写也能编译通过，IDE 不报错
- 实际上它是：默认 `RetentionPolicy.CLASS`，注解在运行时已经消失，切面读不到，权限校验静默失效
- 为什么初学者容易误会：没有任何报错提示，功能看起来"跑起来了"但切面不生效
- 正确理解方式：AOP 场景下，`@Retention(RetentionPolicy.RUNTIME)` 是必写项，少了它注解对切面来说等于不存在

---

**误区 4：`String value()` 是一个普通方法**
- 表面上看起来像：注解里定义了一个叫 `value` 的方法
- 实际上它是：注解的参数定义。`@RequirePermission("ADMIN")` 里的 `"ADMIN"` 就是传给这个"参数"的值
- 为什么初学者容易误会：语法上确实长得像方法声明
- 正确理解方式：注解体里的 `Xxx xxx()` 统一理解为"这个注解能携带的参数"，不是方法

---

## 9. 一句话带走

> `@interface` 让你造出一个自己的"标签"，贴在需要的方法上；切面看到这个标签就介入处理，没贴的方法完全不受影响——这是比包名匹配更精准的 AOP 控制方式。
