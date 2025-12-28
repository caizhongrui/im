package com.im.admin.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志注解
 * 标注在需要记录操作日志的方法上
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AuditAction {

    /**
     * 操作类型
     */
    String action();

    /**
     * 模块
     */
    String module();

    /**
     * 操作描述
     */
    String description() default "";

    /**
     * 目标类型
     */
    String targetType() default "";
}
