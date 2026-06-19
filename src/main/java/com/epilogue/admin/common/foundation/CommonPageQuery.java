package com.epilogue.admin.common.foundation;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 通用分页查询参数
 */
@Data
@Schema(description = "通用分页查询参数")
public class CommonPageQuery implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "页码，从 1 开始", example = "1")
    @Min(value = 1, message = "页码必须大于等于 1")
    private Integer page = 1;

    @Schema(description = "每页条数，最大 100", example = "10")
    @Min(value = 1, message = "每页条数必须大于等于 1")
    @Max(value = 100, message = "每页条数不能超过 100")
    private Integer size = 10;

    @Schema(description = "关键词，最多 50 个字符", example = "admin")
    @Size(max = 50, message = "关键词长度不能超过 50 个字符")
    private String keyword;

    @Schema(description = "状态筛选：0 正常/成功，1 停用/失败", example = "0")
    @Pattern(regexp = "^[01]$", message = "状态只能是 0 或 1")
    private String status;
}
