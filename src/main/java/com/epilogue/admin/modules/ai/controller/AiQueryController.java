package com.epilogue.admin.modules.ai.controller;

import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.constant.BusinessType;
import com.epilogue.admin.common.core.domain.ApiResponse;
import com.epilogue.admin.common.exception.ServiceException;
import com.epilogue.admin.modules.ai.dto.Nl2SqlRequest;
import com.epilogue.admin.modules.ai.dto.Nl2SqlResponseVo;
import com.epilogue.admin.modules.ai.model.AiQueryResult;
import com.epilogue.admin.modules.ai.service.AiQueryService;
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

    private final AiQueryService aiQueryService;

    public AiQueryController(AiQueryService aiQueryService) {
        this.aiQueryService = aiQueryService;
    }

    @Operation(summary = "自然语言查询", description = "输入自然语言问题，AI 自动生成 SQL 并返回查询结果")
    @OperationLog(title = "AI 智能查询", businessType = BusinessType.QUERY)
    @PostMapping("/query")
    public ApiResponse query(@Valid @RequestBody Nl2SqlRequest request) {
        try {
            AiQueryResult result = aiQueryService.query(request.getQuestion());
            return ApiResponse.success(toVo(result));
        } catch (IllegalArgumentException e) {
            throw new ServiceException(e.getMessage());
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
