package com.epilogue.admin.modules.content.service;

import com.epilogue.admin.modules.content.service.impl.DataScreenServiceImpl;

import com.epilogue.admin.modules.ai.runtime.AiMetricsService;
import com.epilogue.admin.modules.auth.mapper.UserMapper;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.modules.content.mapper.FileMapper;
import com.epilogue.admin.modules.content.mapper.TableDataMapper;
import com.epilogue.admin.modules.content.model.TableData;
import com.epilogue.admin.modules.system.mapper.OperationLogMapper;
import com.epilogue.admin.modules.system.model.OperationLog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 数据大屏服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class DataScreenServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private TableDataMapper tableDataMapper;

    @Mock
    private FileMapper fileMapper;

    @Mock
    private OperationLogMapper operationLogMapper;

    @Mock
    private AiMetricsService aiMetricsService;

    @InjectMocks
    private DataScreenServiceImpl dataScreenService;

    @BeforeEach
    void setUp() {
        when(userMapper.selectCount(any())).thenReturn(10L);
        when(tableDataMapper.selectCount(any())).thenReturn(20L);
        when(fileMapper.selectCount(any())).thenReturn(5L);
        when(operationLogMapper.selectCount(any())).thenReturn(100L);
        when(aiMetricsService.snapshot()).thenReturn(Collections.singletonMap("aiQueryCount", 50L));
    }

    @Test
    @DisplayName("获取大屏统计数据")
    void stats() {
        when(tableDataMapper.selectList(any())).thenReturn(Collections.singletonList(
                TableData.create("测试", "A类", new BigDecimal("100"), "已完成", LocalDate.now())));
        when(operationLogMapper.selectList(any())).thenReturn(Collections.emptyList());

        Map<String, Object> result = dataScreenService.stats();

        assertNotNull(result);
        assertEquals(10L, result.get("totalUsers"));
        assertEquals(20L, result.get("totalData"));
        assertEquals(5L, result.get("totalFiles"));
        assertEquals(100L, result.get("totalLogs"));
        assertEquals(50L, result.get("aiQueryCount"));
        assertNotNull(result.get("monthlyData"));
        assertNotNull(result.get("userTrend"));
        assertNotNull(result.get("categoryDistribution"));
        assertNotNull(result.get("statusDistribution"));
        assertNotNull(result.get("recentLogs"));
    }
}
