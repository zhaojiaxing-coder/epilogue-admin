package com.epilogue.admin.modules.content.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.epilogue.admin.common.constant.Constants;
import com.epilogue.admin.context.auth.infrastructure.persistence.UserPO;
import com.epilogue.admin.context.auth.infrastructure.persistence.mapper.UserPOMapper;
import com.epilogue.admin.context.system.infrastructure.persistence.OperationLogPO;
import com.epilogue.admin.context.system.infrastructure.persistence.mapper.OperationLogPOMapper;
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

    private final UserPOMapper userPOMapper;
    private final TableDataMapper tableDataMapper;
    private final FileMapper fileMapper;
    private final OperationLogPOMapper operationLogPOMapper;

    public DataScreenServiceImpl(UserPOMapper userPOMapper,
                                 TableDataMapper tableDataMapper,
                                 FileMapper fileMapper,
                                 OperationLogPOMapper operationLogPOMapper) {
        this.userPOMapper = userPOMapper;
        this.tableDataMapper = tableDataMapper;
        this.fileMapper = fileMapper;
        this.operationLogPOMapper = operationLogPOMapper;
    }

    @Override
    public Map<String, Object> stats() {
        long totalUsers = userPOMapper.selectCount(new QueryWrapper<>());
        long totalData = tableDataMapper.selectCount(new QueryWrapper<>());
        long totalFiles = fileMapper.selectCount(new QueryWrapper<>());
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
