package com.epilogue.admin.context.system.interfaces.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

// 操作日志查询参数
@Data
@EqualsAndHashCode(callSuper = true)
public class OperationLogQuery extends CommonPageQuery {
    private String businessType;
    private String operatorName;
}
