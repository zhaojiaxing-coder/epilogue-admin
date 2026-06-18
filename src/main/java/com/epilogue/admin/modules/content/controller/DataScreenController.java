package com.epilogue.admin.modules.content.controller;

import com.epilogue.admin.common.core.domain.ApiResponse;
import com.epilogue.admin.modules.content.service.DataScreenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 数据大屏聚合接口 — 薄适配层，委托 DataScreenService 处理统计逻辑
 *
 * @author epilogue
 */
@Tag(name = "数据大屏", description = "数据大屏聚合统计接口")
@RestController
@RequestMapping("/api/data-screen")
@RequiredArgsConstructor
public class DataScreenController {

    private final DataScreenService dataScreenService;

    @Operation(summary = "获取大屏聚合数据")
    @GetMapping("/stats")
    public ApiResponse stats() {
        Map<String, Object> result = dataScreenService.stats();
        return ApiResponse.success(result);
    }
}
