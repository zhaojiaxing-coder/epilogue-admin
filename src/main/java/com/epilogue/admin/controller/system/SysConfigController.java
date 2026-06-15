package com.epilogue.admin.controller.system;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.core.domain.AjaxResult;
import com.epilogue.admin.common.core.domain.TableDataInfo;
import com.epilogue.admin.dto.CommonPageQuery;
import com.epilogue.admin.entity.SysConfig;
import com.epilogue.admin.mapper.SysConfigMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/** 参数配置接口 */
@Tag(name = "参数配置", description = "系统参数配置接口")
@RestController
@RequestMapping("/api/system/config")
public class SysConfigController {
    @Autowired
    private SysConfigMapper sysConfigMapper;

    @Operation(summary = "分页查询参数")
    @GetMapping("/list")
    public AjaxResult list(@Valid CommonPageQuery query) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        if (query.getKeyword() != null && !query.getKeyword().isBlank()) {
            wrapper.like(SysConfig::getConfigName, query.getKeyword()).or().like(SysConfig::getConfigKey, query.getKeyword());
        }
        wrapper.orderByDesc(SysConfig::getCreateTime);
        IPage<SysConfig> page = sysConfigMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);
        return AjaxResult.success(new TableDataInfo(page.getTotal(), page.getRecords()));
    }

    @Operation(summary = "根据键名查询参数值")
    @GetMapping("/key/{configKey}")
    public AjaxResult getByKey(@PathVariable String configKey) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysConfig::getConfigKey, configKey);
        SysConfig config = sysConfigMapper.selectOne(wrapper);
        return AjaxResult.success(config == null ? null : config.getConfigValue());
    }

    @Operation(summary = "新增参数")
    @OperationLog(title = "参数配置", businessType = "CREATE")
    @PostMapping
    public AjaxResult create(@RequestBody SysConfig config) {
        sysConfigMapper.insert(config);
        return AjaxResult.success();
    }

    @Operation(summary = "更新参数")
    @OperationLog(title = "参数配置", businessType = "UPDATE")
    @PutMapping
    public AjaxResult update(@RequestBody SysConfig config) {
        sysConfigMapper.updateById(config);
        return AjaxResult.success();
    }

    @Operation(summary = "删除参数")
    @OperationLog(title = "参数配置", businessType = "DELETE")
    @DeleteMapping("/{id}")
    public AjaxResult delete(@PathVariable Long id) {
        sysConfigMapper.deleteById(id);
        return AjaxResult.success();
    }
}
