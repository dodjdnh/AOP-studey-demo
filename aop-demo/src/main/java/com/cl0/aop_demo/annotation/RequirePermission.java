package com.cl0.aop_demo.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD) // 这个注解只能加在方法上
@Retention(RetentionPolicy.RUNTIME) // 运行时保留，AOP 才能读到它
public @interface RequirePermission {
    String value(); // 需要的权限名，比如 "ADMIN"
}

 