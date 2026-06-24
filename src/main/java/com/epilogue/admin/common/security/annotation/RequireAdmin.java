package com.epilogue.admin.common.security.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记需要管理员权限的方法。
 * <p>由 {@link com.epilogue.admin.common.security.aop.AdminAuthorizationAspect} AOP 切面拦截，
 * 自动调用 {@link com.epilogue.admin.common.util.SecurityUtils#requireAdmin()} 进行权限校验。</p>
 *
 * @author epilogue
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireAdmin {
}
