package com.graduation.delivery.common.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface LogOperation {
    /**
     * 所属模块
     */
    String module() default "";

    /**
     * 具体动作
     */
    String action() default "";
}
