package com.epilogue.admin.modules.system.controller;

import com.epilogue.admin.common.security.TokenService;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.modules.system.dto.OperationLogQuery;
import com.epilogue.admin.modules.system.model.OperationLog;
import com.epilogue.admin.modules.system.service.OperationLogService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 操作日志控制器集成测试
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class SysOperationLogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private OperationLogService operationLogService;

    @MockitoBean
    private TokenService tokenService;

    private static final String TEST_TOKEN = "test-token-123";
    private static final String AUTH_HEADER = "Bearer test-token-123";

    private void mockAuth() {
        User user = User.create("admin", "pass", "管理员");
        user.setId(1L);
        user.setRole("系统管理员");
        when(tokenService.extractToken(AUTH_HEADER)).thenReturn(TEST_TOKEN);
        when(tokenService.validateToken(TEST_TOKEN)).thenReturn(Optional.of(user));
        doNothing().when(tokenService).refreshToken(TEST_TOKEN);
    }

    @Test
    @DisplayName("分页查询操作日志 - 成功")
    void list_success() throws Exception {
        mockAuth();
        Page<OperationLog> page = new Page<>(1, 10);
        page.setRecords(Collections.singletonList(createOperationLog()));
        page.setTotal(1);
        when(operationLogService.page(any(OperationLogQuery.class))).thenReturn(page);

        mockMvc.perform(get("/api/system/operation-log/list")
                        .header("Authorization", AUTH_HEADER)
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1));
    }

    @Test
    @DisplayName("删除操作日志 - 成功")
    void delete_success() throws Exception {
        mockAuth();
        doNothing().when(operationLogService).delete(1L);

        mockMvc.perform(delete("/api/system/operation-log/1")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("清空操作日志 - 成功")
    void clean_success() throws Exception {
        mockAuth();
        doNothing().when(operationLogService).cleanAll();

        mockMvc.perform(delete("/api/system/operation-log/clean")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    private OperationLog createOperationLog() {
        OperationLog log = new OperationLog();
        log.setId(1L);
        log.setTitle("用户登录");
        log.setBusinessType("LOGIN");
        log.setRequestUri("/api/login");
        log.setOperatorName("admin");
        log.setStatus("0");
        return log;
    }
}
