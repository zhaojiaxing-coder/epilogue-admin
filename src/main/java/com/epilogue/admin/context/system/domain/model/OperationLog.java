package com.epilogue.admin.context.system.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 操作日志领域模型
 *
 * @author epilogue
 */
@Getter
@Setter
public class OperationLog implements Serializable {

    private Long id;
    private String title;
    private String businessType;
    private String method;
    private String requestMethod;
    private String requestUri;
    private String operatorName;
    private String operatorIp;
    private String params;
    private String result;
    private String status;
    private String errorMsg;
    private Long costTime;
    private LocalDateTime createTime;

}
