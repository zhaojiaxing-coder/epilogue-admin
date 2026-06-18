package com.epilogue.admin.common.annotation;

import com.epilogue.admin.common.constant.BusinessType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// 操作日志注解，用于标记需要记录审计日志的接口方法。
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OperationLog {
    // 模块标题
    String title();

    // 业务类型
    BusinessType businessType() default BusinessType.OTHER;
}
