package com.epilogue.admin.context.ai.application.command;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * NL2SQL 查询命令
 *
 * @author epilogue
 */
@Setter
@Getter
public class Nl2SqlCommand {

    @NotBlank(message = "问题不能为空")
    private String question;

    public Nl2SqlCommand() {}

    public Nl2SqlCommand(String question) {
        this.question = question;
    }
}
