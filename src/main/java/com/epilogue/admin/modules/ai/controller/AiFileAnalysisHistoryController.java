package com.epilogue.admin.modules.ai.controller;

import com.epilogue.admin.common.foundation.Messages;
import com.epilogue.admin.common.foundation.ApiResponse;
import com.epilogue.admin.common.foundation.TableDataInfo;
import com.epilogue.admin.common.foundation.CommonPageQuery;
import com.epilogue.admin.modules.ai.service.AiFileAnalysisHistoryService;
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
 * AI 文件分析历史控制器。
 *
 * @author epilogue
 */
@Tag(name = "AI 文件分析历史", description = "AI 多模态文件分析历史记录")
@RestController
@RequestMapping("/api/ai/file-history")
@RequiredArgsConstructor
@Validated
public class AiFileAnalysisHistoryController {

    private final AiFileAnalysisHistoryService historyService;

    @Operation(summary = "查询文件分析历史列表")
    @GetMapping("/list")
    public ApiResponse<TableDataInfo> list(@Valid CommonPageQuery query) {
        return ApiResponse.success(historyService.listPage(query));
    }

    @Operation(summary = "删除单条文件分析历史")
    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable Long id) {
        historyService.delete(id);
        return ApiResponse.success(Messages.DELETE_SUCCESS);
    }

    @Operation(summary = "清空文件分析历史")
    @DeleteMapping("/clear")
    public ApiResponse<String> clear() {
        historyService.clear();
        return ApiResponse.success(Messages.CLEAR_SUCCESS);
    }
}
