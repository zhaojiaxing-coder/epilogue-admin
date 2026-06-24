package com.epilogue.admin.common.security.aop;

import com.epilogue.admin.common.security.annotation.RequireAdmin;
import com.epilogue.admin.common.util.SecurityUtils;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

/**
 * 管理员权限校验 AOP 切面。
 * <p>拦截所有标注了 {@link RequireAdmin} 的方法，在执行前自动校验当前用户是否为管理员。</p>
 *
 * @author epilogue
 */
@Aspect
@Component
public class AdminAuthorizationAspect {

    @Before("@annotation(requireAdmin)")
    public void before(RequireAdmin requireAdmin) {
        SecurityUtils.requireAdmin();
    }

}
