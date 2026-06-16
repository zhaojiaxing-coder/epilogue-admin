package com.epilogue.admin.context.system.interfaces;

import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.core.domain.AjaxResult;
import com.epilogue.admin.context.system.application.ConfigApplicationService;
import com.epilogue.admin.context.system.domain.model.Config;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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

    private final ConfigApplicationService configApplicationService;

    public SysConfigController(ConfigApplicationService configApplicationService) {
        this.configApplicationService = configApplicationService;
    }

    @Operation(summary = "查询参数列表")
    @GetMapping("/list")
    public AjaxResult list() {
        return AjaxResult.success(configApplicationService.listAll());
    }

    @Operation(summary = "根据键名查询参数值")
    @GetMapping("/key/{configKey}")
    public AjaxResult getByKey(@PathVariable String configKey) {
        String value = configApplicationService.getValueByKey(configKey);
        return AjaxResult.success(value);
    }

    @Operation(summary = "新增参数")
    @OperationLog(title = "参数配置", businessType = "CREATE")
    @PostMapping
    public AjaxResult create(@RequestBody Config config) {
        configApplicationService.create(config);
        return AjaxResult.success();
    }

    @Operation(summary = "更新参数")
    @OperationLog(title = "参数配置", businessType = "UPDATE")
    @PutMapping
    public AjaxResult update(@RequestBody Config config) {
        configApplicationService.update(config);
        return AjaxResult.success();
    }

    @Operation(summary = "删除参数")
    @OperationLog(title = "参数配置", businessType = "DELETE")
    @DeleteMapping("/{id}")
    public AjaxResult delete(@PathVariable Long id) {
        configApplicationService.delete(id);
        return AjaxResult.success();
    }
}
