package com.xdj.myproject.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 动态数据源切换注解，可标注在方法或类上，方法上的注解优先于类上的注解。
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
public @interface DS {

    /**
     * 数据源标识，对应 DynamicDataSource 中注册的 key，默认使用 master。
     */
    String value() default "master";
}
