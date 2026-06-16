package com.epilogue.admin.controller.system;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.core.domain.AjaxResult;
import com.epilogue.admin.common.core.domain.TableDataInfo;
import com.epilogue.admin.common.constant.UserConstants;
import com.epilogue.admin.dto.CommonPageQuery;
import com.epilogue.admin.entity.SysDictData;
import com.epilogue.admin.entity.SysDictType;
import com.epilogue.admin.service.system.ISysDictDataService;
import com.epilogue.admin.service.system.ISysDictTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

// 字典管理接口
@Tag(name = "字典管理", description = "字典类型与字典数据接口")
@RestController
@RequestMapping("/api/system/dict")
public class SysDictController {

    @Autowired
    private ISysDictTypeService dictTypeService;

    @Autowired
    private ISysDictDataService dictDataService;

    @Operation(summary = "分页查询字典类型")
    @GetMapping("/type/list")
    public AjaxResult typeList(@Valid CommonPageQuery query) {
        LambdaQueryWrapper<SysDictType> wrapper = new LambdaQueryWrapper<>();
        if (query.getKeyword() != null && !query.getKeyword().isBlank()) {
            wrapper.like(SysDictType::getDictName, query.getKeyword()).or().like(SysDictType::getDictType, query.getKeyword());
        }
        if (query.getStatus() != null && !query.getStatus().isBlank()) {
            wrapper.eq(SysDictType::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(SysDictType::getCreateTime);
        IPage<SysDictType> page = dictTypeService.page(new Page<>(query.getPage(), query.getSize()), wrapper);
        return AjaxResult.success(new TableDataInfo(page.getTotal(), page.getRecords()));
    }

    @Operation(summary = "新增字典类型")
    @OperationLog(title = "字典管理", businessType = "CREATE")
    @PostMapping("/type")
    public AjaxResult createType(@RequestBody SysDictType type) {
        dictTypeService.save(type);
        return AjaxResult.success();
    }

    @Operation(summary = "更新字典类型")
    @OperationLog(title = "字典管理", businessType = "UPDATE")
    @PutMapping("/type")
    public AjaxResult updateType(@RequestBody SysDictType type) {
        dictTypeService.updateById(type);
        return AjaxResult.success();
    }

    @Operation(summary = "删除字典类型")
    @OperationLog(title = "字典管理", businessType = "DELETE")
    @DeleteMapping("/type/{id}")
    public AjaxResult deleteType(@PathVariable Long id) {
        dictTypeService.removeById(id);
        return AjaxResult.success();
    }

    @Operation(summary = "查询字典数据")
    @GetMapping("/data/{dictType}")
    public AjaxResult dataByType(@PathVariable String dictType) {
        LambdaQueryWrapper<SysDictData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDictData::getDictType, dictType).eq(SysDictData::getStatus, UserConstants.USER_STATUS_OK).orderByAsc(SysDictData::getSort);
        return AjaxResult.success(dictDataService.list(wrapper));
    }

    @Operation(summary = "分页查询字典数据")
    @GetMapping("/data/list")
    public AjaxResult dataList(@RequestParam(required = false) String dictType, @Valid CommonPageQuery query) {
        LambdaQueryWrapper<SysDictData> wrapper = new LambdaQueryWrapper<>();
        if (dictType != null && !dictType.isBlank()) {
            wrapper.eq(SysDictData::getDictType, dictType);
        }
        if (query.getKeyword() != null && !query.getKeyword().isBlank()) {
            wrapper.like(SysDictData::getLabel, query.getKeyword()).or().like(SysDictData::getValue, query.getKeyword());
        }
        wrapper.orderByAsc(SysDictData::getSort).orderByDesc(SysDictData::getCreateTime);
        IPage<SysDictData> page = dictDataService.page(new Page<>(query.getPage(), query.getSize()), wrapper);
        return AjaxResult.success(new TableDataInfo(page.getTotal(), page.getRecords()));
    }

    @Operation(summary = "新增字典数据")
    @OperationLog(title = "字典管理", businessType = "CREATE")
    @PostMapping("/data")
    public AjaxResult createData(@RequestBody SysDictData data) {
        dictDataService.save(data);
        return AjaxResult.success();
    }

    @Operation(summary = "更新字典数据")
    @OperationLog(title = "字典管理", businessType = "UPDATE")
    @PutMapping("/data")
    public AjaxResult updateData(@RequestBody SysDictData data) {
        dictDataService.updateById(data);
        return AjaxResult.success();
    }

    @Operation(summary = "删除字典数据")
    @OperationLog(title = "字典管理", businessType = "DELETE")
    @DeleteMapping("/data/{id}")
    public AjaxResult deleteData(@PathVariable Long id) {
        dictDataService.removeById(id);
        return AjaxResult.success();
    }
}
