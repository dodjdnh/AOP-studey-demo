package com.cl0.aop_demo.aspect;

import com.cl0.aop_demo.annotation.RequirePermission;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(0) // 权限检查优先级最高，放在最外层
public class PermissionAspect {

    // 模拟当前登录用户的权限（真实项目里从 Token 或 Session 里取）
    private static final String CURRENT_USER_ROLE = "USER";

    @Around("@annotation(requirePermission)")
    // ↑ 注意：@annotation(requirePermission) 表示"拦截所有加了 @RequirePermission 的方法"
    // 参数名 requirePermission 必须和注解里的参数名一致，Spring会自动把注解实例注入进来
    public Object checkPermission(ProceedingJoinPoint joinPoint, RequirePermission requirePermission) throws Throwable {
        String required = requirePermission.value(); // 拿到注解上写的权限值，比如 "ADMIN"

        System.out.println("[PERMISSION] 当前用户角色：" + CURRENT_USER_ROLE
                + "，需要权限：" + required);

        if (!CURRENT_USER_ROLE.equals(required)) {
            // 权限不足，直接返回，不调用 proceed()，业务方法不执行
            System.out.println("[PERMISSION] 权限不足，拦截请求");
            return "无权限：需要 " + required + " 角色";
        }

        System.out.println("[PERMISSION] 权限校验通过");
        return joinPoint.proceed();
    }
}