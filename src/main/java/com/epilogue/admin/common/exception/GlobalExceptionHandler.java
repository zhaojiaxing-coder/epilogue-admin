package com.epilogue.admin.common.exception;

import com.epilogue.admin.common.foundation.Messages;
import com.epilogue.admin.common.foundation.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MissingServletRequestParameterException;

import jakarta.validation.ConstraintViolationException;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 全局异常处理器，统一拦截所有未捕获异常并返回 ApiResponse 格式
 *
 * @author epilogue
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 业务异常处理
    @ExceptionHandler(ServiceException.class)
    public ApiResponse handleServiceException(ServiceException e) {
        log.warn("业务异常: code={}, message={}", e.getCode(), e.getMessage());
        if (e.getDetails() != null) {
            return ApiResponse.error(e.getCode(), e.getMessage(), e.getDetails());
        }
        return ApiResponse.error(e.getCode(), e.getMessage());
    }

    // 应用层常见业务参数/状态异常处理
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ApiResponse handleBusinessRuntimeException(RuntimeException e) {
        log.warn("业务运行时异常: {}", e.getMessage());
        return ApiResponse.error(ErrorCode.BUSINESS_ERROR, e.getMessage());
    }

    // 参数校验异常处理
    @ExceptionHandler(BindException.class)
    public ApiResponse handleBindException(BindException e) {
        List<Map<String, String>> details = e.getBindingResult().getFieldErrors().stream()
                .map(this::toFieldErrorDetail)
                .collect(Collectors.toList());
        log.warn("参数绑定失败: {}", details);
        return ApiResponse.error(ErrorCode.PARAM_VALIDATION_FAILED, ErrorCode.PARAM_VALIDATION_FAILED.getMessage(), details);
    }

    // RequestBody 参数校验异常处理
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResponse handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        List<Map<String, String>> details = e.getBindingResult().getFieldErrors().stream()
                .map(this::toFieldErrorDetail)
                .collect(Collectors.toList());
        log.warn("请求体参数校验失败: {}", details);
        return ApiResponse.error(ErrorCode.PARAM_VALIDATION_FAILED, ErrorCode.PARAM_VALIDATION_FAILED.getMessage(), details);
    }

    // 单个参数约束校验异常处理
    @ExceptionHandler(ConstraintViolationException.class)
    public ApiResponse handleConstraintViolationException(ConstraintViolationException e) {
        List<Map<String, String>> details = e.getConstraintViolations().stream()
                .map(violation -> Map.of(
                        "field", violation.getPropertyPath().toString(),
                        "message", violation.getMessage()))
                .collect(Collectors.toList());
        log.warn("参数约束校验失败: {}", details);
        return ApiResponse.error(ErrorCode.PARAM_VALIDATION_FAILED, ErrorCode.PARAM_VALIDATION_FAILED.getMessage(), details);
    }

    // 缺少必要请求参数
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ApiResponse handleMissingServletRequestParameterException(MissingServletRequestParameterException e) {
        Map<String, String> detail = Map.of(
                "field", e.getParameterName(),
                "message", Messages.MISSING_PARAM);
        log.warn("缺少必要参数: {}", detail);
        return ApiResponse.error(ErrorCode.PARAM_ERROR, ErrorCode.PARAM_ERROR.getMessage(), List.of(detail));
    }

    // 参数类型转换异常
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ApiResponse handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e) {
        Map<String, String> detail = Map.of(
                "field", e.getName(),
                "message", Messages.TYPE_MISMATCH);
        log.warn("参数类型错误: name={}, value={}", e.getName(), e.getValue());
        return ApiResponse.error(ErrorCode.PARAM_TYPE_MISMATCH, ErrorCode.PARAM_TYPE_MISMATCH.getMessage(), List.of(detail));
    }

    // JSON 格式错误
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ApiResponse handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        log.warn("请求体格式错误: {}", e.getMessage());
        return ApiResponse.error(ErrorCode.REQUEST_BODY_INVALID);
    }

    // 文件 IO 异常
    @ExceptionHandler(IOException.class)
    public ApiResponse handleIOException(IOException e) {
        log.error("文件IO异常: {}", e.getMessage(), e);
        return ApiResponse.error(ErrorCode.SYSTEM_ERROR, Messages.FILE_OP_FAILED);
    }

    // 兜底异常处理
    @ExceptionHandler(Exception.class)
    public ApiResponse handleException(Exception e, HttpServletRequest request) {
        log.error("未处理异常 [{}] {}: ", request.getMethod(), request.getRequestURI(), e);
        return ApiResponse.error(ErrorCode.SYSTEM_ERROR);
    }

    private Map<String, String> toFieldErrorDetail(FieldError error) {
        return Map.of(
                "field", error.getField(),
                "message", error.getDefaultMessage() == null ? Messages.PARAM_INVALID : error.getDefaultMessage());
    }
}
