package com.epilogue.admin.modules.system.log.controller;

import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.constant.BusinessType;
import com.epilogue.admin.common.constant.Messages;
import com.epilogue.admin.common.core.domain.ApiResponse;
import com.epilogue.admin.common.core.domain.TableDataInfo;
import com.epilogue.admin.modules.system.log.dto.OperationLogQuery;
import com.epilogue.admin.modules.system.log.service.OperationLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 操作日志管理接口
 */
@Tag(name = "操作日志", description = "操作日志查询与清理")
@RestController
@RequestMapping("/api/system/operation-log")
@Validated
public class SysOperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    @Operation(summary = "分页查询操作日志")
    @GetMapping("/list")
    public ApiResponse list(@Valid OperationLogQuery query) {
        var page = operationLogService.page(query);
        return ApiResponse.success(new TableDataInfo(page.getTotal(), page.getRecords()));
    }

    @Operation(summary = "删除操作日志")
    @OperationLog(title = "操作日志", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public ApiResponse delete(@PathVariable Long id) {
        operationLogService.delete(id);
        return ApiResponse.success(Messages.DELETE_SUCCESS);
    }

    @Operation(summary = "清空操作日志")
    @OperationLog(title = "操作日志", businessType = BusinessType.CLEAN)
    @DeleteMapping("/clean")
    public ApiResponse clean() {
        operationLogService.cleanAll();
        return ApiResponse.success(Messages.CLEAR_SUCCESS);
    }
}
