package com.epilogue.admin.modules.system.controller;

import com.epilogue.admin.common.log.OperationLog;
import com.epilogue.admin.common.log.BusinessType;
import com.epilogue.admin.common.foundation.ApiResponse;
import com.epilogue.admin.common.util.SecurityUtils;
import com.epilogue.admin.modules.system.model.Config;
import com.epilogue.admin.modules.system.service.ConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 参数配置接口
 *
 * @author epilogue
 */
@Tag(name = "参数配置", description = "系统参数配置接口")
@RestController
@RequestMapping("/api/system/config")
public class SysConfigController {

    private final ConfigService configService;

    public SysConfigController(ConfigService configService) {
        this.configService = configService;
    }

    @Operation(summary = "查询参数列表")
    @GetMapping("/list")
    public ApiResponse list() {
        SecurityUtils.requireAdmin();
        return ApiResponse.success(configService.listAll());
    }

    @Operation(summary = "根据键名查询参数值")
    @GetMapping("/key/{configKey}")
    public ApiResponse getByKey(@PathVariable String configKey) {
        SecurityUtils.requireAdmin();
        String value = configService.getValueByKey(configKey);
        return ApiResponse.success(value);
    }

    @Operation(summary = "新增参数")
    @OperationLog(title = "参数配置", businessType = BusinessType.CREATE)
    @PostMapping
    public ApiResponse create(@Valid @RequestBody Config config) {
        SecurityUtils.requireAdmin();
        configService.create(config);
        return ApiResponse.success();
    }

    @Operation(summary = "更新参数")
    @OperationLog(title = "参数配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public ApiResponse update(@Valid @RequestBody Config config) {
        SecurityUtils.requireAdmin();
        configService.update(config);
        return ApiResponse.success();
    }

    @Operation(summary = "删除参数")
    @OperationLog(title = "参数配置", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public ApiResponse delete(@PathVariable Long id) {
        SecurityUtils.requireAdmin();
        configService.delete(id);
        return ApiResponse.success();
    }
}
