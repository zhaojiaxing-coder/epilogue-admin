package com.epilogue.admin.modules.system.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 操作日志模型，映射 sys_operation_log 表。
 *
 * @author epilogue
 */
@Data
@TableName("sys_operation_log")
public class OperationLog implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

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
