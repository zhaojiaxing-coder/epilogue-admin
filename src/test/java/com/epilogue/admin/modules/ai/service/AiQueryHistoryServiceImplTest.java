package com.epilogue.admin.modules.ai.service;

import com.epilogue.admin.modules.ai.service.impl.AiQueryHistoryServiceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.epilogue.admin.common.foundation.TableDataInfo;
import com.epilogue.admin.common.foundation.CommonPageQuery;
import com.epilogue.admin.modules.ai.runtime.AiMetricsService;
import com.epilogue.admin.modules.ai.mapper.AiQueryHistoryMapper;
import com.epilogue.admin.modules.ai.model.AiQueryHistory;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.common.security.AuthenticationContextHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiQueryHistoryServiceImplTest {

    private AiQueryHistoryMapper historyMapper;
    private AiMetricsService metricsService;
    private AiQueryHistoryServiceImpl historyService;

    @BeforeEach
    void setUp() {
        historyMapper = mock(AiQueryHistoryMapper.class);
        metricsService = mock(AiMetricsService.class);
        historyService = new AiQueryHistoryServiceImpl(historyMapper, metricsService);

        User user = new User();
        user.setId(1001L);
        user.setUsername("tester");
        AuthenticationContextHolder.setContext(user);
    }

    @AfterEach
    void tearDown() {
        AuthenticationContextHolder.clearContext();
    }

    @Test
    @DisplayName("查询历史时缺少用户上下文返回空结果且不访问数据库")
    void listReturnsEmptyWhenUserMissing() {
        AuthenticationContextHolder.clearContext();

        TableDataInfo result = historyService.listPage(new CommonPageQuery());

        assertEquals(0, result.getTotal());
        verify(historyMapper, never()).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("删除单条历史时使用条件删除而不是直接按 ID 删除")
    void deleteUsesScopedWrapper() {
        when(historyMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(1);

        historyService.delete(88L);

        ArgumentCaptor<LambdaQueryWrapper<AiQueryHistory>> captor = ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        verify(historyMapper).delete(captor.capture());
        verify(historyMapper, never()).deleteById(88L);
        assertNotNull(captor.getValue());
        verify(metricsService, never()).recordHistoryAccessDenied(88L);
    }

    @Test
    @DisplayName("删除历史时缺少用户上下文拒绝执行数据库删除")
    void deleteRejectsWhenUserMissing() {
        AuthenticationContextHolder.clearContext();

        historyService.delete(77L);

        verify(historyMapper, never()).delete(any(LambdaQueryWrapper.class));
        verify(metricsService).recordHistoryAccessDenied(77L);
    }

    @Test
    @DisplayName("删除 0 行时记录历史越权/不存在指标")
    void recordAccessDeniedWhenDeleteNothing() {
        when(historyMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(0);

        historyService.delete(99L);

        verify(metricsService).recordHistoryAccessDenied(99L);
    }

    @Test
    @DisplayName("清空历史时缺少用户上下文拒绝执行全表删除")
    void clearRejectsWhenUserMissing() {
        AuthenticationContextHolder.clearContext();

        historyService.clear();

        verify(historyMapper, never()).delete(any(LambdaQueryWrapper.class));
    }
}
