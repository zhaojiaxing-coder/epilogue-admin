package com.epilogue.admin.modules.system.dict.controller;

import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.constant.BusinessType;
import com.epilogue.admin.common.core.domain.ApiResponse;
import com.epilogue.admin.modules.system.dict.model.DictType;
import com.epilogue.admin.modules.system.dict.model.DictData;
import com.epilogue.admin.modules.system.dict.service.DictService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 字典管理接口
 *
 * @author epilogue
 */
@Tag(name = "字典管理", description = "字典类型与字典数据接口")
@RestController
@RequestMapping("/api/system/dict")
public class SysDictController {

    private final DictService dictService;

    public SysDictController(DictService dictService) {
        this.dictService = dictService;
    }

    // ---- 字典类型 ----

    @Operation(summary = "查询字典类型列表")
    @GetMapping("/type/list")
    public ApiResponse<List<DictType>> typeList() {
        return ApiResponse.success(dictService.listTypes());
    }

    @Operation(summary = "新增字典类型")
    @OperationLog(title = "字典管理", businessType = BusinessType.CREATE)
    @PostMapping("/type")
    public ApiResponse<Void> createType(@Valid @RequestBody DictType type) {
        dictService.createType(type);
        return ApiResponse.success();
    }

    @Operation(summary = "更新字典类型")
    @OperationLog(title = "字典管理", businessType = BusinessType.UPDATE)
    @PutMapping("/type")
    public ApiResponse<Void> updateType(@Valid @RequestBody DictType type) {
        dictService.updateType(type);
        return ApiResponse.success();
    }

    @Operation(summary = "删除字典类型")
    @OperationLog(title = "字典管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/type/{id}")
    public ApiResponse<Void> deleteType(@PathVariable Long id) {
        dictService.deleteType(id);
        return ApiResponse.success();
    }

    // ---- 字典数据 ----

    @Operation(summary = "根据类型查询字典数据")
    @GetMapping("/data/{dictType}")
    public ApiResponse<List<DictData>> dataByType(@PathVariable String dictType) {
        return ApiResponse.success(dictService.listDataByType(dictType));
    }

    @Operation(summary = "查询字典数据列表")
    @GetMapping("/data/list")
    public ApiResponse<List<DictData>> dataList() {
        return ApiResponse.success(dictService.listAllData());
    }

    @Operation(summary = "新增字典数据")
    @OperationLog(title = "字典管理", businessType = BusinessType.CREATE)
    @PostMapping("/data")
    public ApiResponse<Void> createData(@Valid @RequestBody DictData data) {
        dictService.createData(data);
        return ApiResponse.success();
    }

    @Operation(summary = "更新字典数据")
    @OperationLog(title = "字典管理", businessType = BusinessType.UPDATE)
    @PutMapping("/data")
    public ApiResponse<Void> updateData(@Valid @RequestBody DictData data) {
        dictService.updateData(data);
        return ApiResponse.success();
    }

    @Operation(summary = "删除字典数据")
    @OperationLog(title = "字典管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/data/{id}")
    public ApiResponse<Void> deleteData(@PathVariable Long id) {
        dictService.deleteData(id);
        return ApiResponse.success();
    }
}
