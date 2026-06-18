package com.epilogue.admin.modules.system.config.controller;

import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.constant.BusinessType;
import com.epilogue.admin.common.core.domain.ApiResponse;
import com.epilogue.admin.modules.system.config.model.Config;
import com.epilogue.admin.modules.system.config.service.ConfigService;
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
        return ApiResponse.success(configService.listAll());
    }

    @Operation(summary = "根据键名查询参数值")
    @GetMapping("/key/{configKey}")
    public ApiResponse getByKey(@PathVariable String configKey) {
        String value = configService.getValueByKey(configKey);
        return ApiResponse.success(value);
    }

    @Operation(summary = "新增参数")
    @OperationLog(title = "参数配置", businessType = BusinessType.CREATE)
    @PostMapping
    public ApiResponse create(@Valid @RequestBody Config config) {
        configService.create(config);
        return ApiResponse.success();
    }

    @Operation(summary = "更新参数")
    @OperationLog(title = "参数配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public ApiResponse update(@Valid @RequestBody Config config) {
        configService.update(config);
        return ApiResponse.success();
    }

    @Operation(summary = "删除参数")
    @OperationLog(title = "参数配置", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public ApiResponse delete(@PathVariable Long id) {
        configService.delete(id);
        return ApiResponse.success();
    }
}
