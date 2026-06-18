package com.epilogue.admin.common.aspect;

import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.constant.BusinessType;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

// 操作日志 AOP，异步记录接口调用的操作人、参数、结果、耗时与异常信息。
@Aspect
@Component
public class OperationLogAspect {

    private static final Logger log = LoggerFactory.getLogger(OperationLogAspect.class);

    @Autowired
    private OperationLogAsyncWriter asyncWriter;

    @Around("@annotation(com.epilogue.admin.common.annotation.OperationLog)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        Throwable error = null;
        Object result = null;
        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable ex) {
            error = ex;
            throw ex;
        } finally {
            try {
                MethodSignature signature = (MethodSignature) joinPoint.getSignature();
                Method method = signature.getMethod();
                OperationLog annotation = method.getAnnotation(OperationLog.class);
                HttpServletRequest request = currentRequest();

                asyncWriter.saveLog(asyncWriter.buildLog(
                        annotation.title(),
                        annotation.businessType().name(),
                        method.getName(),
                        joinPoint.getTarget().getClass().getName(),
                        request,
                        joinPoint.getArgs(),
                        result,
                        error,
                        System.currentTimeMillis() - start
                ));
            } catch (Exception e) {
                log.warn("保存操作日志失败", e);
            }
        }
    }

    private HttpServletRequest currentRequest() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attrs == null ? null : attrs.getRequest();
    }
}
