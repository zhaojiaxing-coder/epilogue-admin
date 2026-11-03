package com.epilogue.admin.modules.system.controller;

import com.epilogue.admin.common.log.OperationLog;
import com.epilogue.admin.common.log.BusinessType;
import com.epilogue.admin.common.foundation.Messages;
import com.epilogue.admin.common.foundation.ApiResponse;
import com.epilogue.admin.common.foundation.TableDataInfo;
import com.epilogue.admin.common.exception.ErrorCode;
import com.epilogue.admin.common.exception.ServiceException;
import com.epilogue.admin.common.security.annotation.RequireAdmin;
import com.epilogue.admin.common.util.SecurityUtils;
import com.epilogue.admin.modules.system.dto.OperationLogQuery;
import com.epilogue.admin.modules.system.service.OperationLogService;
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
    @RequireAdmin
    public ApiResponse list(@Valid OperationLogQuery query) {
        var page = operationLogService.page(query);
        return ApiResponse.success(new TableDataInfo(page.getTotal(), page.getRecords()));
    }

    @Operation(summary = "查询我的操作日志")
    @GetMapping("/my")
    public ApiResponse my(@Valid OperationLogQuery query) {
        String username = SecurityUtils.getUsername();
        if (username == null) {
            throw new ServiceException(ErrorCode.UNAUTHORIZED);
        }
        var page = operationLogService.pageOwn(query, username);
        return ApiResponse.success(new TableDataInfo(page.getTotal(), page.getRecords()));
    }

    @Operation(summary = "删除操作日志")
    @OperationLog(title = "操作日志", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    @RequireAdmin
    public ApiResponse delete(@PathVariable Long id) {
        operationLogService.delete(id);
        return ApiResponse.success(Messages.DELETE_SUCCESS);
    }

    @Operation(summary = "清空操作日志")
    @OperationLog(title = "操作日志", businessType = BusinessType.CLEAN)
    @DeleteMapping("/clean")
    @RequireAdmin
    public ApiResponse clean() {
        operationLogService.cleanAll();
        return ApiResponse.success(Messages.CLEAR_SUCCESS);
    }
}
