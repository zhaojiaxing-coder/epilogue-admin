package com.epilogue.admin.context.ai.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * NL2SQL 查询请求 DTO
 *
 * @author epilogue
 */
@Data
public class Nl2SqlRequest {

    @NotBlank(message = "问题不能为空")
    private String question;
}
