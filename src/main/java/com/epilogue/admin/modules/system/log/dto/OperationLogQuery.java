package com.epilogue.admin.modules.system.log.dto;

import com.epilogue.admin.common.dto.CommonPageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 操作日志查询参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "操作日志查询参数")
public class OperationLogQuery extends CommonPageQuery {
    @Schema(description = "业务类型", example = "LOGIN")
    @Size(max = 30, message = "业务类型长度不能超过 30 个字符")
    @Pattern(regexp = "^[A-Z_]*$", message = "业务类型只能包含大写字母和下划线")
    private String businessType;

    @Schema(description = "操作人用户名", example = "admin")
    @Size(max = 50, message = "操作人长度不能超过 50 个字符")
    private String operatorName;

    // Explicit getters/setters
    public String getBusinessType() { return businessType; }
    public void setBusinessType(String businessType) { this.businessType = businessType; }

    public String getOperatorName() { return operatorName; }
    public void setOperatorName(String operatorName) { this.operatorName = operatorName; }
}
