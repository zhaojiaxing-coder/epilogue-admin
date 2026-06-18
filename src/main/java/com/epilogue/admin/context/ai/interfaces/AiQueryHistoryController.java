package com.epilogue.admin.context.ai.interfaces;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.epilogue.admin.common.core.domain.ApiResponse;
import com.epilogue.admin.common.core.domain.TableDataInfo;
import com.epilogue.admin.common.utils.SecurityUtils;
import com.epilogue.admin.context.system.interfaces.dto.CommonPageQuery;
import com.epilogue.admin.context.ai.infrastructure.persistence.AiQueryHistoryPO;
import com.epilogue.admin.context.ai.infrastructure.persistence.mapper.AiQueryHistoryPOMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AI 查询历史控制器
 *
 * @author epilogue
 */
@Tag(name = "AI 查询历史", description = "AI 自然语言查询历史记录")
@RestController
@RequestMapping("/api/ai/query-history")
@RequiredArgsConstructor
@Validated
public class AiQueryHistoryController {

    private final AiQueryHistoryPOMapper historyMapper;

    @Operation(summary = "查询历史列表")
    @GetMapping("/list")
    public ApiResponse list(@Valid CommonPageQuery query) {
        Long userId = SecurityUtils.getUserId();
        LambdaQueryWrapper<AiQueryHistoryPO> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(AiQueryHistoryPO::getUserId, userId);
        }
        wrapper.orderByDesc(AiQueryHistoryPO::getCreateTime);

        Page<AiQueryHistoryPO> result = historyMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);
        return ApiResponse.success(new TableDataInfo(result.getTotal(), result.getRecords()));
    }

    @Operation(summary = "删除单条历史")
    @DeleteMapping("/{id}")
    public ApiResponse delete(@PathVariable Long id) {
        historyMapper.deleteById(id);
        return ApiResponse.success("删除成功");
    }

    @Operation(summary = "清空历史")
    @DeleteMapping("/clear")
    public ApiResponse clear() {
        Long userId = SecurityUtils.getUserId();
        LambdaQueryWrapper<AiQueryHistoryPO> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(AiQueryHistoryPO::getUserId, userId);
        }
        historyMapper.delete(wrapper);
        return ApiResponse.success("清空成功");
    }
}
