package com.epilogue.admin.context.ai.interfaces;

import com.epilogue.admin.common.core.domain.ApiResponse;
import com.epilogue.admin.common.core.domain.TableDataInfo;
import com.epilogue.admin.common.constant.Messages;
import com.epilogue.admin.context.ai.service.AiQueryHistoryService;
import com.epilogue.admin.context.system.interfaces.dto.CommonPageQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI 查询历史控制器 — 薄适配层，委托 AiQueryHistoryService 处理业务逻辑
 *
 * @author epilogue
 */
@Tag(name = "AI 查询历史", description = "AI 自然语言查询历史记录")
@RestController
@RequestMapping("/api/ai/query-history")
@RequiredArgsConstructor
@Validated
public class AiQueryHistoryController {

    private final AiQueryHistoryService historyService;

    @Operation(summary = "查询历史列表")
    @GetMapping("/list")
    public ApiResponse list(@Valid CommonPageQuery query) {
        TableDataInfo result = historyService.listPage(query);
        return ApiResponse.success(result);
    }

    @Operation(summary = "删除单条历史")
    @DeleteMapping("/{id}")
    public ApiResponse delete(@PathVariable Long id) {
        historyService.delete(id);
        return ApiResponse.success(Messages.DELETE_SUCCESS);
    }

    @Operation(summary = "清空历史")
    @DeleteMapping("/clear")
    public ApiResponse clear() {
        historyService.clear();
        return ApiResponse.success(Messages.CLEAR_SUCCESS);
    }
}
