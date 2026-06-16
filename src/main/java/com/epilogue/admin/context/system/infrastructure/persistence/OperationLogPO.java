package com.epilogue.admin.context.system.infrastructure.persistence;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_operation_log")
public class OperationLogPO {
    @TableId(type = IdType.AUTO)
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
