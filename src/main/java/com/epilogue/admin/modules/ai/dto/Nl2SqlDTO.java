package com.epilogue.admin.modules.ai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * NL2SQL 查询 DTO
 *
 * @author epilogue
 */
@Setter
@Getter
public class Nl2SqlDTO {

    @NotBlank(message = "问题不能为空")
    private String question;

    public Nl2SqlDTO() {}

    public Nl2SqlDTO(String question) {
        this.question = question;
    }
}
