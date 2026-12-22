package com.xdj.myproject.aspect;

import com.xdj.myproject.annotation.DS;
import com.xdj.myproject.config.DynamicDataSourceContextHolder;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.lang.reflect.Method;

/**
 * 动态数据源切面：拦截标注了 @DS 的方法或类，在方法执行前切换数据源，执行后恢复。
 */
@Aspect
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class DynamicDataSourceAspect {

    @Around("@annotation(com.xdj.myproject.annotation.DS) || @within(com.xdj.myproject.annotation.DS)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        Class<?> targetClass = joinPoint.getTarget() != null
                ? joinPoint.getTarget().getClass()
                : method.getDeclaringClass();
        // 兼容接口代理：优先读取实现类方法上的注解
        Method specificMethod = AopUtils.getMostSpecificMethod(method, targetClass);
        DS ds = AnnotatedElementUtils.findMergedAnnotation(specificMethod, DS.class);
        if (ds == null) {
            ds = AnnotatedElementUtils.findMergedAnnotation(targetClass, DS.class);
        }
        if (ds == null || !StringUtils.hasText(ds.value())) {
            return joinPoint.proceed();
        }

        DynamicDataSourceContextHolder.push(ds.value());
        try {
            return joinPoint.proceed();
        } finally {
            DynamicDataSourceContextHolder.poll();
        }
    }
}
