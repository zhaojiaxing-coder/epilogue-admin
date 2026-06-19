package com.epilogue.admin.modules.content.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.constant.BusinessType;
import com.epilogue.admin.common.constant.Messages;
import com.epilogue.admin.common.core.ApiResponse;
import com.epilogue.admin.common.core.BaseController;
import com.epilogue.admin.common.core.TableDataInfo;
import com.epilogue.admin.common.exception.ErrorCode;
import com.epilogue.admin.common.exception.ServiceException;
import com.epilogue.admin.modules.content.dto.TableDataQuery;
import com.epilogue.admin.modules.content.dto.TableDataResponse;
import com.epilogue.admin.modules.content.model.TableData;
import com.epilogue.admin.modules.content.service.TableDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 业务数据 CRUD 控制器，匹配前端 TableView.vue 的数据格式
 *
 * @author epilogue
 */
@Tag(name = "数据管理", description = "业务数据 CRUD 接口")
@RestController
@RequestMapping("/api/table")
@Validated
public class TableDataController extends BaseController {

    @Autowired
    private TableDataService tableDataService;

    @Operation(summary = "分页列表查询")
    @OperationLog(title = "数据管理", businessType = BusinessType.QUERY)
    @GetMapping("/list")
    public ApiResponse list(@Valid TableDataQuery query) {
        IPage<TableData> page = tableDataService.listPage(
                query.getPage(), query.getSize(),
                query.getKeyword(), query.getCategory(), query.getStatus());

        List<TableDataResponse> responseList = page.getRecords().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        TableDataInfo dataInfo = new TableDataInfo(page.getTotal(), responseList);
        return ApiResponse.success(dataInfo);
    }

    @Operation(summary = "查询单条记录")
    @OperationLog(title = "数据管理", businessType = BusinessType.QUERY)
    @GetMapping("/{id}")
    public ApiResponse getById(@PathVariable Long id) {
        TableData entity = tableDataService.getById(id);
        if (entity == null) {
            throw new ServiceException(ErrorCode.NOT_FOUND, Messages.RECORD_NOT_FOUND);
        }
        return ApiResponse.success(toResponse(entity));
    }

    @Operation(summary = "新增记录")
    @OperationLog(title = "数据管理", businessType = BusinessType.CREATE)
    @PostMapping
    public ApiResponse create(@Valid @RequestBody TableData entity) {
        tableDataService.create(entity);
        return ApiResponse.success();
    }

    @Operation(summary = "编辑记录")
    @OperationLog(title = "数据管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public ApiResponse update(@Valid @RequestBody TableData entity) {
        tableDataService.update(entity);
        return ApiResponse.success();
    }

    @Operation(summary = "删除记录")
    @OperationLog(title = "数据管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public ApiResponse delete(@PathVariable Long id) {
        tableDataService.delete(id);
        return ApiResponse.success();
    }

    @Operation(summary = "批量删除")
    @OperationLog(title = "数据管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/batch")
    public ApiResponse batchDelete(@RequestBody @NotEmpty(message = "删除 ID 列表不能为空") List<Long> ids) {
        for (Long id : ids) {
            tableDataService.delete(id);
        }
        return ApiResponse.success();
    }

    private TableDataResponse toResponse(TableData entity) {
        String statusType = switch (entity.getStatus()) {
            case "已完成" -> "success";
            case "待审核" -> "warning";
            default -> "";
        };
        return TableDataResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .category(entity.getCategory())
                .amount(entity.getAmount() != null ? "¥" + entity.getAmount().toString() : "¥0")
                .status(entity.getStatus())
                .statusType(statusType)
                .date(entity.getDate() != null ? entity.getDate().toString() : "")
                .build();
    }
}
