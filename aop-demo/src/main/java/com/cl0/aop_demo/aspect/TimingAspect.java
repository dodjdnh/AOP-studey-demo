package com.cl0.aop_demo.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(1) 
public class TimingAspect {

    @Around("execution(* com.cl0.aop_demo.service.*.*(..))")
    public Object recordTiming(ProceedingJoinPoint joinPoint) throws Throwable {
        // ↑ 注意：@Around 用的是 ProceedingJoinPoint，不是 JoinPoint
        // 区别：ProceedingJoinPoint 多了一个 proceed() 方法，用来执行目标方法
        System.out.println("开始计时");

        String methodName = joinPoint.getSignature().getName();
        long start = System.currentTimeMillis();

        Object result = joinPoint.proceed(); // 这一行才是真正执行目标方法
                                             // 如果你不调用它，目标方法就不会执行！

        long cost = System.currentTimeMillis() - start;
        System.out.println("[TIMING] " + methodName + " 耗时：" + cost + "ms");

        return result; // 把目标方法的返回值原样返回出去
    }
}