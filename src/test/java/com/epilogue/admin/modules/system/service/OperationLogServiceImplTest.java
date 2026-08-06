package com.epilogue.admin.modules.system.service;

import com.epilogue.admin.modules.system.service.impl.OperationLogServiceImpl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.epilogue.admin.modules.system.dto.OperationLogQuery;
import com.epilogue.admin.modules.system.mapper.OperationLogMapper;
import com.epilogue.admin.modules.system.model.OperationLog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 操作日志服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class OperationLogServiceImplTest {

    @Mock
    private OperationLogMapper operationLogMapper;

    @InjectMocks
    private OperationLogServiceImpl operationLogService;

    private OperationLog sampleLog;

    @BeforeEach
    void setUp() {
        sampleLog = new OperationLog();
        sampleLog.setId(1L);
        sampleLog.setTitle("用户登录");
        sampleLog.setBusinessType("LOGIN");
        sampleLog.setRequestUri("/api/login");
        sampleLog.setOperatorName("admin");
        sampleLog.setStatus("0");
    }

    @Test
    @DisplayName("分页查询 - 无条件")
    void page_noCondition() {
        OperationLogQuery query = new OperationLogQuery();
        query.setPage(1);
        query.setSize(10);

        Page<OperationLog> page = new Page<>(1, 10);
        page.setRecords(Collections.singletonList(sampleLog));
        page.setTotal(1);
        when(operationLogMapper.selectPage(any(Page.class), any())).thenReturn(page);

        IPage<OperationLog> result = operationLogService.page(query);

        assertEquals(1, result.getTotal());
        assertEquals("用户登录", result.getRecords().get(0).getTitle());
    }

    @Test
    @DisplayName("分页查询 - 带全部条件")
    void page_withAllConditions() {
        OperationLogQuery query = new OperationLogQuery();
        query.setPage(1);
        query.setSize(10);
        query.setKeyword("登录");
        query.setBusinessType("LOGIN");
        query.setOperatorName("admin");
        query.setStatus("0");

        Page<OperationLog> page = new Page<>(1, 10);
        page.setRecords(Collections.singletonList(sampleLog));
        page.setTotal(1);
        when(operationLogMapper.selectPage(any(Page.class), any())).thenReturn(page);

        IPage<OperationLog> result = operationLogService.page(query);

        assertEquals(1, result.getTotal());
    }

    @Test
    @DisplayName("保存日志")
    void save() {
        when(operationLogMapper.insert(any(OperationLog.class))).thenReturn(1);

        operationLogService.save(sampleLog);

        verify(operationLogMapper).insert(sampleLog);
    }

    @Test
    @DisplayName("删除日志")
    void delete() {
        when(operationLogMapper.deleteById(1L)).thenReturn(1);

        operationLogService.delete(1L);

        verify(operationLogMapper).deleteById(1L);
    }

    @Test
    @DisplayName("清空全部日志")
    void cleanAll() {
        when(operationLogMapper.delete(any())).thenReturn(10);

        operationLogService.cleanAll();

        verify(operationLogMapper).delete(any());
    }
}
