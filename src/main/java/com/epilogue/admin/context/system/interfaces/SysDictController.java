package com.epilogue.admin.context.system.interfaces;

import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.core.domain.ApiResponse;
import com.epilogue.admin.context.system.application.DictApplicationService;
import com.epilogue.admin.context.system.domain.model.DictType;
import com.epilogue.admin.context.system.domain.model.DictData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 字典管理接口
 *
 * @author epilogue
 */
@Tag(name = "字典管理", description = "字典类型与字典数据接口")
@RestController
@RequestMapping("/api/system/dict")
public class SysDictController {

    private final DictApplicationService dictApplicationService;

    public SysDictController(DictApplicationService dictApplicationService) {
        this.dictApplicationService = dictApplicationService;
    }

    // ---- 字典类型 ----

    @Operation(summary = "查询字典类型列表")
    @GetMapping("/type/list")
    public ApiResponse typeList() {
        return ApiResponse.success(dictApplicationService.listTypes());
    }

    @Operation(summary = "新增字典类型")
    @OperationLog(title = "字典管理", businessType = "CREATE")
    @PostMapping("/type")
    public ApiResponse createType(@Valid @RequestBody DictType type) {
        dictApplicationService.createType(type);
        return ApiResponse.success();
    }

    @Operation(summary = "更新字典类型")
    @OperationLog(title = "字典管理", businessType = "UPDATE")
    @PutMapping("/type")
    public ApiResponse updateType(@Valid @RequestBody DictType type) {
        dictApplicationService.updateType(type);
        return ApiResponse.success();
    }

    @Operation(summary = "删除字典类型")
    @OperationLog(title = "字典管理", businessType = "DELETE")
    @DeleteMapping("/type/{id}")
    public ApiResponse deleteType(@PathVariable Long id) {
        dictApplicationService.deleteType(id);
        return ApiResponse.success();
    }

    // ---- 字典数据 ----

    @Operation(summary = "根据类型查询字典数据")
    @GetMapping("/data/{dictType}")
    public ApiResponse dataByType(@PathVariable String dictType) {
        return ApiResponse.success(dictApplicationService.listDataByType(dictType));
    }

    @Operation(summary = "查询字典数据列表")
    @GetMapping("/data/list")
    public ApiResponse dataList() {
        return ApiResponse.success(dictApplicationService.listAllData());
    }

    @Operation(summary = "新增字典数据")
    @OperationLog(title = "字典管理", businessType = "CREATE")
    @PostMapping("/data")
    public ApiResponse createData(@Valid @RequestBody DictData data) {
        dictApplicationService.createData(data);
        return ApiResponse.success();
    }

    @Operation(summary = "更新字典数据")
    @OperationLog(title = "字典管理", businessType = "UPDATE")
    @PutMapping("/data")
    public ApiResponse updateData(@Valid @RequestBody DictData data) {
        dictApplicationService.updateData(data);
        return ApiResponse.success();
    }

    @Operation(summary = "删除字典数据")
    @OperationLog(title = "字典管理", businessType = "DELETE")
    @DeleteMapping("/data/{id}")
    public ApiResponse deleteData(@PathVariable Long id) {
        dictApplicationService.deleteData(id);
        return ApiResponse.success();
    }
}
