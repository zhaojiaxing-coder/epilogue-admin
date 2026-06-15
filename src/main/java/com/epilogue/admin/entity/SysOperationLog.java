package com.epilogue.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 操作日志实体 */
@Data
@TableName("sys_operation_log")
public class SysOperationLog {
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
