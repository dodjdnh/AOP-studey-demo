package com.cl0.aop_demo.aspect;



import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect // 告诉 Spring：这个类是一个切面
@Component // 告诉 Spring：把这个类纳入容器管理（跟 @Service 一个意思）
@Order(2)
public class LogAspect {

    // 切点：作用在 com.cl0.aop_demo.service 包下所有类的所有方法
    // execution(* com.cl0.aop_demo.service.*.*(..)) 解释：
    // * → 任意返回值
    // com.cl0.aop_demo.service.* → service 包下任意类
    // .* → 任意方法名
    // (..) → 任意参数

    @Before("execution(* com.cl0.aop_demo.service.*.*(..))")
    public void logBefore(JoinPoint joinPoint) {
        // JoinPoint 是什么：代表"当前被拦截的那个方法的信息"
        // joinPoint.getSignature().getName() 能拿到方法名
        // joinPoint.getArgs() 能拿到入参列表
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        System.out.println("[LOG] 开始执行 " + methodName + "，参数：" +
                java.util.Arrays.toString(args));
    }

    @After("execution(* com.cl0.aop_demo.service.*.*(..))")
    public void logAfter(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        System.out.println("[LOG] " + methodName + " 执行完成");
    }
}
