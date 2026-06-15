package com.epilogue.admin.controller.system;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.core.domain.AjaxResult;
import com.epilogue.admin.common.core.domain.TableDataInfo;
import com.epilogue.admin.dto.OperationLogQuery;
import com.epilogue.admin.entity.SysOperationLog;
import com.epilogue.admin.mapper.SysOperationLogMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/** 操作日志管理接口 */
@Tag(name = "操作日志", description = "操作日志查询与清理")
@RestController
@RequestMapping("/api/system/operation-log")
public class SysOperationLogController {

    @Autowired
    private SysOperationLogMapper operationLogMapper;

    @Operation(summary = "分页查询操作日志")
    @GetMapping("/list")
    public AjaxResult list(@Valid OperationLogQuery query) {
        LambdaQueryWrapper<SysOperationLog> wrapper = new LambdaQueryWrapper<>();
        if (query.getKeyword() != null && !query.getKeyword().isBlank()) {
            wrapper.and(w -> w.like(SysOperationLog::getTitle, query.getKeyword())
                    .or().like(SysOperationLog::getRequestUri, query.getKeyword())
                    .or().like(SysOperationLog::getOperatorName, query.getKeyword()));
        }
        if (query.getBusinessType() != null && !query.getBusinessType().isBlank()) {
            wrapper.eq(SysOperationLog::getBusinessType, query.getBusinessType());
        }
        if (query.getOperatorName() != null && !query.getOperatorName().isBlank()) {
            wrapper.like(SysOperationLog::getOperatorName, query.getOperatorName());
        }
        if (query.getStatus() != null && !query.getStatus().isBlank()) {
            wrapper.eq(SysOperationLog::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(SysOperationLog::getCreateTime);
        IPage<SysOperationLog> page = operationLogMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);
        return AjaxResult.success(new TableDataInfo(page.getTotal(), page.getRecords()));
    }

    @Operation(summary = "删除操作日志")
    @OperationLog(title = "操作日志", businessType = "DELETE")
    @DeleteMapping("/{id}")
    public AjaxResult delete(@PathVariable Long id) {
        operationLogMapper.deleteById(id);
        return AjaxResult.success();
    }

    @Operation(summary = "清空操作日志")
    @OperationLog(title = "操作日志", businessType = "CLEAN")
    @DeleteMapping("/clean")
    public AjaxResult clean() {
        operationLogMapper.delete(new QueryWrapper<>());
        return AjaxResult.success();
    }
}
