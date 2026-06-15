package com.epilogue.admin.common.aspect;

import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.utils.SecurityUtils;
import com.epilogue.admin.entity.SysOperationLog;
import com.epilogue.admin.entity.SysUser;
import com.epilogue.admin.mapper.SysOperationLogMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * 操作日志 AOP，记录接口调用的操作人、参数、结果、耗时与异常信息。
 */
@Slf4j
@Aspect
@Component
public class OperationLogAspect {

    @Autowired
    private SysOperationLogMapper operationLogMapper;

    @Autowired
    private ObjectMapper objectMapper;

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
                saveLog(joinPoint, result, error, System.currentTimeMillis() - start);
            } catch (Exception e) {
                log.warn("保存操作日志失败", e);
            }
        }
    }

    private void saveLog(ProceedingJoinPoint joinPoint, Object result, Throwable error, long costTime) throws Exception {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperationLog annotation = method.getAnnotation(OperationLog.class);
        HttpServletRequest request = currentRequest();

        SysOperationLog logEntity = new SysOperationLog();
        logEntity.setTitle(annotation.title());
        logEntity.setBusinessType(annotation.businessType());
        logEntity.setMethod(joinPoint.getTarget().getClass().getName() + "." + method.getName());
        logEntity.setRequestMethod(request != null ? request.getMethod() : null);
        logEntity.setRequestUri(request != null ? request.getRequestURI() : null);
        logEntity.setOperatorIp(getClientIp(request));
        logEntity.setOperatorName(getOperatorName());
        logEntity.setParams(serializeArgs(joinPoint.getArgs()));
        logEntity.setResult(truncate(toJson(result), 4000));
        logEntity.setStatus(error == null ? "0" : "1");
        logEntity.setErrorMsg(error == null ? null : truncate(error.getMessage(), 4000));
        logEntity.setCostTime(costTime);
        logEntity.setCreateTime(LocalDateTime.now());
        operationLogMapper.insert(logEntity);
    }

    private HttpServletRequest currentRequest() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attrs == null ? null : attrs.getRequest();
    }

    private String getOperatorName() {
        try {
            SysUser user = SecurityUtils.getLoginUser();
            return user == null ? "anonymous" : user.getUsername();
        } catch (Exception e) {
            return "anonymous";
        }
    }

    private String getClientIp(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String serializeArgs(Object[] args) {
        String params = Arrays.stream(args)
                .filter(arg -> !(arg instanceof MultipartFile))
                .map(this::toJson)
                .collect(Collectors.joining(","));
        return truncate(params, 4000);
    }

    private String toJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return String.valueOf(value);
        }
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
