package com.epilogue.admin.modules.content.controller;

import com.epilogue.admin.common.security.TokenService;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.modules.content.service.DataScreenService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 数据大屏控制器集成测试
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class DataScreenControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private DataScreenService dataScreenService;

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
    @DisplayName("获取大屏统计数据 - 成功")
    void stats_success() throws Exception {
        mockAuth();
        when(dataScreenService.stats()).thenReturn(
                Map.of("totalUsers", 10L, "totalData", 20L, "monthlyData", Collections.emptyList()));

        mockMvc.perform(get("/api/data-screen/stats")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.totalUsers").value(10));
    }
}
