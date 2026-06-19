package com.epilogue.admin.common.aspect;

import com.epilogue.admin.common.constant.Constants;
import com.epilogue.admin.common.constant.OperationStatus;
import com.epilogue.admin.common.context.RequestContext;
import com.epilogue.admin.common.core.ApiResponse;
import com.epilogue.admin.common.exception.ErrorCode;
import com.epilogue.admin.common.exception.ServiceException;
import com.epilogue.admin.common.utils.SecurityUtils;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.modules.system.log.model.OperationLog;
import com.epilogue.admin.modules.system.log.service.OperationLogService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 操作日志异步写入服务
 *
 * @author epilogue
 */
@Component
public class OperationLogAsyncWriter {

    private static final Logger log = LoggerFactory.getLogger(OperationLogAsyncWriter.class);

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private ObjectMapper objectMapper;

    @Async
    public void saveLog(OperationLog logEntity) {
        try {
            operationLogService.save(logEntity);
        } catch (Exception e) {
            log.warn("异步保存操作日志失败", e);
        }
    }

    public OperationLog buildLog(String title, String businessType, String methodName,
                                  String className, HttpServletRequest request,
                                  Object[] args, Object result, Throwable error, long costTime) {
        boolean success = isSuccessResult(result, error);
        Integer errorCode = resolveErrorCode(result, error);
        String errorMessage = resolveErrorMessage(result, error);
        String traceId = RequestContext.getTraceId();

        OperationLog logEntity = new OperationLog();
        logEntity.setTitle(title);
        logEntity.setBusinessType(businessType);
        logEntity.setMethod(className + "." + methodName);
        logEntity.setRequestMethod(request != null ? request.getMethod() : null);
        logEntity.setRequestUri(request != null ? request.getRequestURI() : null);
        logEntity.setOperatorIp(getClientIp(request));
        logEntity.setOperatorName(getOperatorName());
        logEntity.setParams(serializeArgs(args));
        logEntity.setResult(truncate(toJson(result), Constants.LOG_TRUNCATE_LENGTH));
        logEntity.setStatus(success ? OperationStatus.SUCCESS : OperationStatus.FAILURE);
        logEntity.setErrorMsg(success ? null : buildErrorMsg(traceId, errorCode, errorMessage));
        logEntity.setCostTime(costTime);
        logEntity.setCreateTime(LocalDateTime.now());
        return logEntity;
    }

    private String getOperatorName() {
        try {
            User user = SecurityUtils.getLoginUser();
            return user == null ? Constants.ANONYMOUS_USER : user.getUsername();
        } catch (Exception e) {
            return Constants.ANONYMOUS_USER;
        }
    }

    private String getClientIp(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String forwarded = request.getHeader(Constants.HEADER_X_FORWARDED_FOR);
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String serializeArgs(Object[] args) {
        String params = Arrays.stream(args)
                .filter(arg -> !(arg instanceof MultipartFile))
                .filter(arg -> !(arg instanceof ServletRequest))
                .filter(arg -> !(arg instanceof ServletResponse))
                .map(this::toJson)
                .collect(Collectors.joining(","));
        return truncate(params, Constants.LOG_TRUNCATE_LENGTH);
    }

    private String toJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return maskSensitive(objectMapper.writeValueAsString(value));
        } catch (Exception e) {
            return maskSensitive(String.valueOf(value));
        }
    }

    private boolean isSuccessResult(Object result, Throwable error) {
        if (error != null) {
            return false;
        }
        if (result instanceof ApiResponse<?> response) {
            return response.isSuccess();
        }
        if (result instanceof Map<?, ?> map) {
            Object code = map.get("code");
            return code == null || String.valueOf(ErrorCode.SUCCESS.getCode()).equals(String.valueOf(code));
        }
        return true;
    }

    private Integer resolveErrorCode(Object result, Throwable error) {
        if (error instanceof ServiceException serviceException) {
            return serviceException.getCode();
        }
        if (result instanceof ApiResponse<?> response) {
            return response.getCode();
        }
        if (result instanceof Map<?, ?> map) {
            Object code = map.get("code");
            if (code instanceof Number number) {
                return number.intValue();
            }
            if (code != null) {
                try {
                    return Integer.parseInt(String.valueOf(code));
                } catch (NumberFormatException ignored) {
                    return null;
                }
            }
        }
        return error == null ? null : ErrorCode.SYSTEM_ERROR.getCode();
    }

    private String resolveErrorMessage(Object result, Throwable error) {
        if (error != null) {
            return error.getMessage();
        }
        if (result instanceof ApiResponse<?> response) {
            return response.getMessage();
        }
        if (result instanceof Map<?, ?> map) {
            Object message = map.get("message");
            return message == null ? null : String.valueOf(message);
        }
        return null;
    }

    private String buildErrorMsg(String traceId, Integer errorCode, String errorMessage) {
        StringBuilder builder = new StringBuilder();
        if (traceId != null && !traceId.isBlank()) {
            builder.append("traceId=").append(traceId);
        }
        if (errorCode != null) {
            appendSeparator(builder).append("code=").append(errorCode);
        }
        if (errorMessage != null && !errorMessage.isBlank()) {
            appendSeparator(builder).append("message=").append(errorMessage);
        }
        return truncate(builder.toString(), Constants.LOG_TRUNCATE_LENGTH);
    }

    private StringBuilder appendSeparator(StringBuilder builder) {
        if (builder.length() > 0) {
            builder.append("; ");
        }
        return builder;
    }

    // 敏感字段名（JSON key 或 Java 字段名）
    private static final String[] SENSITIVE_FIELDS = {
            "password", "oldPassword", "newPassword", "confirmPassword",
            "token", "accessToken", "refreshToken", "authorization",
            "secret", "apiKey", "apiSecret", "privateKey",
            "creditCard", "cardNo", "idCard", "phone", "mobile", "email"
    };

    private String maskSensitive(String value) {
        if (value == null) {
            return null;
        }
        String masked = value;

        // 1. 脱敏 JSON/表单中的敏感字段值
        // 匹配："password": "xxx" 或 password=xxx 或 "password":"xxx"
        for (String field : SENSITIVE_FIELDS) {
            masked = masked.replaceAll(
                    "(?i)(\"?" + field + "\"?\\s*[:=]\\s*\"?)[^\",}\\s&]+\"?",
                    "$1******\""
            );
        }

        // 2. 脱敏 Bearer Token
        masked = masked.replaceAll("(?i)(Bearer\\s+)[A-Za-z0-9._~+/=-]+", "$1******");

        // 3. 脱敏基本认证头
        masked = masked.replaceAll("(?i)(Basic\\s+)[A-Za-z0-9+/=]+", "$1******");

        // 4. 脱敏手机号（保留前3后4）
        masked = masked.replaceAll("(1[3-9]\\d)\\d{4}(\\d{4})", "$1****$2");

        // 5. 脱敏身份证号（保留前6后4）
        masked = masked.replaceAll("(\\d{6})\\d{8,10}(\\d{4})", "$1**********$2");

        // 6. 脱敏银行卡号（保留前6后4）
        masked = masked.replaceAll("(\\d{6})\\d{6,10}(\\d{4})", "$1******$2");

        return masked;
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
