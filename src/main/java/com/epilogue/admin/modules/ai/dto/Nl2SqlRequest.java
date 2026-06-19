package com.epilogue.admin.modules.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * NL2SQL 查询请求。
 *
 * @author epilogue
 */
@Data
@Schema(description = "AI 自然语言查询请求")
public class Nl2SqlRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "自然语言查询问题", example = "统计最近 7 天新增用户数")
    @NotBlank(message = "问题不能为空")
    @Size(max = 500, message = "问题长度不能超过 500 个字符")
    private String question;

}
