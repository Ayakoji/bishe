package com.station.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperationLogAnnotation {

    /**
     * 模块名
     */
    String module() default "";

    /**
     * 操作描述
     */
    String operation() default "";
}
