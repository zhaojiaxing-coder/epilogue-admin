package com.epilogue.admin.common.aspect;

import com.epilogue.admin.common.utils.SecurityUtils;
import com.epilogue.admin.context.auth.domain.model.User;
import com.epilogue.admin.context.system.domain.model.OperationLog;
import com.epilogue.admin.context.system.domain.repository.OperationLogRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * 操作日志异步写入服务
 *
 * @author epilogue
 */
@Slf4j
@Component
public class OperationLogAsyncWriter {

    @Autowired
    private OperationLogRepository operationLogRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Async
    public void saveLog(OperationLog logEntity) {
        try {
            operationLogRepository.save(logEntity);
        } catch (Exception e) {
            log.warn("异步保存操作日志失败", e);
        }
    }

    public OperationLog buildLog(String title, String businessType, String methodName,
                                  String className, HttpServletRequest request,
                                  Object[] args, Object result, Throwable error, long costTime) {
        OperationLog logEntity = new OperationLog();
        logEntity.setTitle(title);
        logEntity.setBusinessType(businessType);
        logEntity.setMethod(className + "." + methodName);
        logEntity.setRequestMethod(request != null ? request.getMethod() : null);
        logEntity.setRequestUri(request != null ? request.getRequestURI() : null);
        logEntity.setOperatorIp(getClientIp(request));
        logEntity.setOperatorName(getOperatorName());
        logEntity.setParams(serializeArgs(args));
        logEntity.setResult(truncate(toJson(result), 4000));
        logEntity.setStatus(error == null ? "0" : "1");
        logEntity.setErrorMsg(error == null ? null : truncate(error.getMessage(), 4000));
        logEntity.setCostTime(costTime);
        logEntity.setCreateTime(LocalDateTime.now());
        return logEntity;
    }

    private String getOperatorName() {
        try {
            User user = SecurityUtils.getLoginUser();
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
