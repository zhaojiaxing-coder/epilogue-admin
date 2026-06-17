package com.epilogue.admin.context.content.interfaces;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.epilogue.admin.common.core.domain.AjaxResult;
import com.epilogue.admin.context.auth.infrastructure.persistence.UserPO;
import com.epilogue.admin.context.auth.infrastructure.persistence.mapper.UserPOMapper;
import com.epilogue.admin.context.content.infrastructure.persistence.TableDataPO;
import com.epilogue.admin.context.content.infrastructure.persistence.mapper.FilePOMapper;
import com.epilogue.admin.context.content.infrastructure.persistence.mapper.TableDataPOMapper;
import com.epilogue.admin.context.system.infrastructure.persistence.OperationLogPO;
import com.epilogue.admin.context.system.infrastructure.persistence.mapper.OperationLogPOMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据大屏聚合接口
 *
 * @author epilogue
 */
@Tag(name = "数据大屏", description = "数据大屏聚合统计接口")
@RestController
@RequestMapping("/api/data-screen")
@RequiredArgsConstructor
public class DataScreenController {

    private final UserPOMapper userPOMapper;
    private final TableDataPOMapper tableDataPOMapper;
    private final FilePOMapper filePOMapper;
    private final OperationLogPOMapper operationLogPOMapper;

    @Operation(summary = "获取大屏聚合数据")
    @GetMapping("/stats")
    public AjaxResult stats() {
        // 1. 统计卡片数据
        long totalUsers = userPOMapper.selectCount(new QueryWrapper<>());
        long totalData = tableDataPOMapper.selectCount(new QueryWrapper<>());
        long totalFiles = filePOMapper.selectCount(new QueryWrapper<>());
        long totalLogs = operationLogPOMapper.selectCount(new QueryWrapper<>());

        // 2. 月度数据量趋势（按 create_time 分组，最近12个月）
        List<Map<String, Object>> monthlyData = getMonthlyTrend();

        // 3. 用户增长趋势（按 create_time 分组，最近12个月）
        List<Map<String, Object>> userTrend = getUserTrend();

        // 4. 分类占比（table_data.category）
        List<Map<String, Object>> categoryDistribution = getCategoryDistribution();

        // 5. 状态分布（table_data.status）
        List<Map<String, Object>> statusDistribution = getStatusDistribution();

        // 6. 最近操作日志
        List<Map<String, Object>> recentLogs = getRecentLogs();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalUsers", totalUsers);
        result.put("totalData", totalData);
        result.put("totalFiles", totalFiles);
        result.put("totalLogs", totalLogs);
        result.put("monthlyData", monthlyData);
        result.put("userTrend", userTrend);
        result.put("categoryDistribution", categoryDistribution);
        result.put("statusDistribution", statusDistribution);
        result.put("recentLogs", recentLogs);

        return AjaxResult.success(result);
    }

    private List<Map<String, Object>> getMonthlyTrend() {
        List<Map<String, Object>> result = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        DateTimeFormatter displayFormatter = DateTimeFormatter.ofPattern("M月");

        LocalDate now = LocalDate.now();
        for (int i = 11; i >= 0; i--) {
            LocalDate month = now.minusMonths(i);
            String monthStr = month.format(formatter);
            String displayMonth = month.format(displayFormatter);

            LocalDateTime start = month.atDay(1).atStartOfDay();
            LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();

            long count = tableDataPOMapper.selectCount(
                new QueryWrapper<TableDataPO>()
                    .ge("create_time", start)
                    .lt("create_time", end)
            );

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("month", displayMonth);
            item.put("value", count);
            result.add(item);
        }
        return result;
    }

    private List<Map<String, Object>> getUserTrend() {
        List<Map<String, Object>> result = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        DateTimeFormatter displayFormatter = DateTimeFormatter.ofPattern("M月");

        LocalDate now = LocalDate.now();
        for (int i = 11; i >= 0; i--) {
            LocalDate month = now.minusMonths(i);
            String displayMonth = month.format(displayFormatter);

            LocalDateTime start = month.atDay(1).atStartOfDay();
            LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();

            long count = userPOMapper.selectCount(
                new QueryWrapper<UserPO>()
                    .ge("create_time", start)
                    .lt("create_time", end)
            );

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("month", displayMonth);
            item.put("value", count);
            result.add(item);
        }
        return result;
    }

    private List<Map<String, Object>> getCategoryDistribution() {
        List<Map<String, Object>> result = new ArrayList<>();
        List<TableDataPO> list = tableDataPOMapper.selectList(new QueryWrapper<>());

        Map<String, Long> categoryCount = new LinkedHashMap<>();
        for (TableDataPO item : list) {
            String category = item.getCategory();
            if (category == null) category = "未分类";
            categoryCount.merge(category, 1L, Long::sum);
        }

        for (Map.Entry<String, Long> entry : categoryCount.entrySet()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", entry.getKey());
            item.put("value", entry.getValue());
            result.add(item);
        }
        return result;
    }

    private List<Map<String, Object>> getStatusDistribution() {
        List<Map<String, Object>> result = new ArrayList<>();
        List<TableDataPO> list = tableDataPOMapper.selectList(new QueryWrapper<>());

        Map<String, Long> statusCount = new LinkedHashMap<>();
        for (TableDataPO item : list) {
            String status = item.getStatus();
            if (status == null) status = "未知";
            statusCount.merge(status, 1L, Long::sum);
        }

        for (Map.Entry<String, Long> entry : statusCount.entrySet()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", entry.getKey());
            item.put("value", entry.getValue());
            result.add(item);
        }
        return result;
    }

    private List<Map<String, Object>> getRecentLogs() {
        List<Map<String, Object>> result = new ArrayList<>();
        List<OperationLogPO> logs = operationLogPOMapper.selectList(
            new QueryWrapper<OperationLogPO>()
                .orderByDesc("create_time")
                .last("LIMIT 10")
        );

        for (OperationLogPO log : logs) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("title", log.getTitle());
            item.put("operator", log.getOperatorName());
            item.put("method", log.getRequestMethod());
            item.put("uri", log.getRequestUri());
            item.put("status", log.getStatus());
            item.put("costTime", log.getCostTime());
            item.put("time", log.getCreateTime() != null
                ? log.getCreateTime().format(DateTimeFormatter.ofPattern("MM-dd HH:mm"))
                : "");
            result.add(item);
        }
        return result;
    }
}
