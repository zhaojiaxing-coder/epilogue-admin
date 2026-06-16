package com.epilogue.admin.context.content.interfaces;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.core.domain.AjaxResult;
import com.epilogue.admin.common.core.domain.BaseController;
import com.epilogue.admin.common.core.domain.TableDataInfo;
import com.epilogue.admin.context.content.application.TableDataApplicationService;
import com.epilogue.admin.context.content.domain.model.TableData;
import com.epilogue.admin.context.content.interfaces.dto.TableDataQuery;
import com.epilogue.admin.context.content.interfaces.dto.TableDataVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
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
public class TableDataController extends BaseController {

    @Autowired
    private TableDataApplicationService tableDataApplicationService;

    // 分页列表查询（支持关键词、分类、状态筛选）
    @Operation(summary = "分页列表查询")
    @OperationLog(title = "数据管理", businessType = "QUERY")
    @GetMapping("/list")
    public AjaxResult list(TableDataQuery query) {
        IPage<TableData> page = tableDataApplicationService.listPage(
                query.getPage(), query.getSize(),
                query.getKeyword(), query.getCategory(), query.getStatus());

        List<TableDataVo> voList = page.getRecords().stream()
                .map(this::toVo)
                .collect(Collectors.toList());

        TableDataInfo dataInfo = new TableDataInfo(page.getTotal(), voList);
        return AjaxResult.success(dataInfo);
    }

    // 根据 ID 查询单条记录
    @Operation(summary = "查询单条记录")
    @OperationLog(title = "数据管理", businessType = "QUERY")
    @GetMapping("/{id}")
    public AjaxResult getById(@PathVariable Long id) {
        TableData entity = tableDataApplicationService.getById(id);
        if (entity == null) {
            return AjaxResult.error("记录不存在");
        }
        return AjaxResult.success(toVo(entity));
    }

    // 新增记录
    @Operation(summary = "新增记录")
    @OperationLog(title = "数据管理", businessType = "CREATE")
    @PostMapping
    public AjaxResult create(@Valid @RequestBody TableData entity) {
        tableDataApplicationService.create(entity);
        return AjaxResult.success();
    }

    // 编辑记录
    @Operation(summary = "编辑记录")
    @OperationLog(title = "数据管理", businessType = "UPDATE")
    @PutMapping
    public AjaxResult update(@Valid @RequestBody TableData entity) {
        tableDataApplicationService.update(entity);
        return AjaxResult.success();
    }

    // 删除单条记录（逻辑删除）
    @Operation(summary = "删除记录")
    @OperationLog(title = "数据管理", businessType = "DELETE")
    @DeleteMapping("/{id}")
    public AjaxResult delete(@PathVariable Long id) {
        tableDataApplicationService.delete(id);
        return AjaxResult.success();
    }

    // 批量删除（逻辑删除）
    @Operation(summary = "批量删除")
    @OperationLog(title = "数据管理", businessType = "DELETE")
    @DeleteMapping("/batch")
    public AjaxResult batchDelete(@RequestBody List<Long> ids) {
        for (Long id : ids) {
            tableDataApplicationService.delete(id);
        }
        return AjaxResult.success();
    }

    // 实体转 VO，格式化金额和状态标签类型
    private TableDataVo toVo(TableData entity) {
        String statusType = switch (entity.getStatus()) {
            case "已完成" -> "success";
            case "待审核" -> "warning";
            default -> "";
        };
        return TableDataVo.builder()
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
