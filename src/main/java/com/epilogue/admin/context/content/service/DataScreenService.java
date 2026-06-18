package com.epilogue.admin.context.content.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.epilogue.admin.common.constant.Constants;
import com.epilogue.admin.context.auth.infrastructure.persistence.UserPO;
import com.epilogue.admin.context.auth.infrastructure.persistence.mapper.UserPOMapper;
import com.epilogue.admin.context.content.infrastructure.persistence.TableDataPO;
import com.epilogue.admin.context.content.infrastructure.persistence.mapper.FilePOMapper;
import com.epilogue.admin.context.content.infrastructure.persistence.mapper.TableDataPOMapper;
import com.epilogue.admin.context.system.infrastructure.persistence.OperationLogPO;
import com.epilogue.admin.context.system.infrastructure.persistence.mapper.OperationLogPOMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据大屏统计服务
 *
 * @author epilogue
 */
@Service
@RequiredArgsConstructor
public class DataScreenService {

    private final UserPOMapper userPOMapper;
    private final TableDataPOMapper tableDataPOMapper;
    private final FilePOMapper filePOMapper;
    private final OperationLogPOMapper operationLogPOMapper;

    public Map<String, Object> stats() {
        long totalUsers = userPOMapper.selectCount(new QueryWrapper<>());
        long totalData = tableDataPOMapper.selectCount(new QueryWrapper<>());
        long totalFiles = filePOMapper.selectCount(new QueryWrapper<>());
        long totalLogs = operationLogPOMapper.selectCount(new QueryWrapper<>());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalUsers", totalUsers);
        result.put("totalData", totalData);
        result.put("totalFiles", totalFiles);
        result.put("totalLogs", totalLogs);
        result.put("monthlyData", getMonthlyTrend());
        result.put("userTrend", getUserTrend());
        result.put("categoryDistribution", getCategoryDistribution());
        result.put("statusDistribution", getStatusDistribution());
        result.put("recentLogs", getRecentLogs());
        return result;
    }

    private List<Map<String, Object>> getMonthlyTrend() {
        List<Map<String, Object>> result = new ArrayList<>();
        DateTimeFormatter displayFormatter = DateTimeFormatter.ofPattern("M月");
        YearMonth now = YearMonth.from(LocalDate.now());

        for (int i = 11; i >= 0; i--) {
            YearMonth month = now.minusMonths(i);
            LocalDateTime start = month.atDay(1).atStartOfDay();
            LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();

            long count = tableDataPOMapper.selectCount(
                    new LambdaQueryWrapper<TableDataPO>()
                            .ge(TableDataPO::getCreateTime, start)
                            .lt(TableDataPO::getCreateTime, end));

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("month", month.format(displayFormatter));
            item.put("value", count);
            result.add(item);
        }
        return result;
    }

    private List<Map<String, Object>> getUserTrend() {
        List<Map<String, Object>> result = new ArrayList<>();
        DateTimeFormatter displayFormatter = DateTimeFormatter.ofPattern("M月");
        YearMonth now = YearMonth.from(LocalDate.now());

        for (int i = 11; i >= 0; i--) {
            YearMonth month = now.minusMonths(i);
            LocalDateTime start = month.atDay(1).atStartOfDay();
            LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();

            long count = userPOMapper.selectCount(
                    new LambdaQueryWrapper<UserPO>()
                            .ge(UserPO::getCreateTime, start)
                            .lt(UserPO::getCreateTime, end));

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("month", month.format(displayFormatter));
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
                new LambdaQueryWrapper<OperationLogPO>()
                        .orderByDesc(OperationLogPO::getCreateTime)
                        .last("LIMIT " + Constants.RECENT_LOG_LIMIT));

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
