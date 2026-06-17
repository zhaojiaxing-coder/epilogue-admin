package com.epilogue.admin.context.ai.interfaces;

import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.core.domain.AjaxResult;
import com.epilogue.admin.context.ai.application.AiQueryApplicationService;
import com.epilogue.admin.context.ai.application.command.Nl2SqlCommand;
import com.epilogue.admin.context.ai.domain.model.AiQueryResult;
import com.epilogue.admin.context.ai.interfaces.dto.Nl2SqlRequest;
import com.epilogue.admin.context.ai.interfaces.dto.Nl2SqlResponseVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI 自然语言查询控制器
 *
 * @author epilogue
 */
@Tag(name = "AI 智能查询", description = "NL2SQL 自然语言转 SQL 查询接口")
@RestController
@RequestMapping("/api/ai")
public class AiQueryController {

    private final AiQueryApplicationService aiQueryApplicationService;

    public AiQueryController(AiQueryApplicationService aiQueryApplicationService) {
        this.aiQueryApplicationService = aiQueryApplicationService;
    }

    @Operation(summary = "自然语言查询", description = "输入自然语言问题，AI 自动生成 SQL 并返回查询结果")
    @OperationLog(title = "AI 智能查询", businessType = "QUERY")
    @PostMapping("/query")
    public AjaxResult query(@Valid @RequestBody Nl2SqlRequest request) {
        try {
            Nl2SqlCommand command = new Nl2SqlCommand(request.getQuestion());
            AiQueryResult result = aiQueryApplicationService.query(command);
            return AjaxResult.success(toVo(result));
        } catch (IllegalArgumentException e) {
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            return AjaxResult.error("AI 查询失败: " + e.getMessage());
        }
    }

    private Nl2SqlResponseVo toVo(AiQueryResult result) {
        return Nl2SqlResponseVo.builder()
                .question(result.getQuestion())
                .generatedSql(result.getGeneratedSql())
                .rows(result.getRows())
                .columns(result.getColumns())
                .chartType(result.getChartType())
                .cacheLevel(result.getCacheLevel())
                .executionTimeMs(result.getExecutionTimeMs())
                .build();
    }
}
