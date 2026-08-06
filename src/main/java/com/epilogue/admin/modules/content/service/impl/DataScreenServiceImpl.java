package com.epilogue.admin.modules.content.service.impl;

import com.epilogue.admin.modules.content.service.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.epilogue.admin.common.foundation.Constants;
import com.epilogue.admin.modules.ai.runtime.AiMetricsService;
import com.epilogue.admin.modules.auth.mapper.UserMapper;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.modules.system.mapper.OperationLogMapper;
import com.epilogue.admin.modules.system.model.OperationLog;
import com.epilogue.admin.modules.content.mapper.FileMapper;
import com.epilogue.admin.modules.content.mapper.TableDataMapper;
import com.epilogue.admin.modules.content.model.TableData;
import com.epilogue.admin.modules.content.service.DataScreenService;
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
 * 数据大屏统计服务实现
 *
 * @author epilogue
 */
@Service
public class DataScreenServiceImpl implements DataScreenService {

    private final UserMapper userMapper;
    private final TableDataMapper tableDataMapper;
    private final FileMapper fileMapper;
    private final OperationLogMapper operationLogMapper;
    private final AiMetricsService aiMetricsService;

    public DataScreenServiceImpl(UserMapper userMapper,
                                 TableDataMapper tableDataMapper,
                                 FileMapper fileMapper,
                                 OperationLogMapper operationLogMapper,
                                 AiMetricsService aiMetricsService) {
        this.userMapper = userMapper;
        this.tableDataMapper = tableDataMapper;
        this.fileMapper = fileMapper;
        this.operationLogMapper = operationLogMapper;
        this.aiMetricsService = aiMetricsService;
    }

    @Override
    public Map<String, Object> stats() {
        long totalUsers = userMapper.selectCount(new QueryWrapper<>());
        long totalData = tableDataMapper.selectCount(new QueryWrapper<>());
        long totalFiles = fileMapper.selectCount(new QueryWrapper<>());
        long totalLogs = operationLogMapper.selectCount(new QueryWrapper<>());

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
        result.putAll(aiMetricsService.snapshot());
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

            long count = tableDataMapper.selectCount(
                    new LambdaQueryWrapper<TableData>()
                            .ge(TableData::getCreateTime, start)
                            .lt(TableData::getCreateTime, end));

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

            long count = userMapper.selectCount(
                    new LambdaQueryWrapper<User>()
                            .ge(User::getCreateTime, start)
                            .lt(User::getCreateTime, end));

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("month", month.format(displayFormatter));
            item.put("value", count);
            result.add(item);
        }
        return result;
    }

    private List<Map<String, Object>> getCategoryDistribution() {
        List<Map<String, Object>> result = new ArrayList<>();
        List<TableData> list = tableDataMapper.selectList(new QueryWrapper<>());

        Map<String, Long> categoryCount = new LinkedHashMap<>();
        for (TableData item : list) {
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
        List<TableData> list = tableDataMapper.selectList(new QueryWrapper<>());

        Map<String, Long> statusCount = new LinkedHashMap<>();
        for (TableData item : list) {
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
        List<OperationLog> logs = operationLogMapper.selectList(
                new LambdaQueryWrapper<OperationLog>()
                        .orderByDesc(OperationLog::getCreateTime)
                        .last("LIMIT " + Constants.RECENT_LOG_LIMIT));

        for (OperationLog log : logs) {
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
