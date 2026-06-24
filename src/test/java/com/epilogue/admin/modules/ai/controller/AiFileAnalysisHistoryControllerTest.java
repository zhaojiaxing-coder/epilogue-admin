package com.epilogue.admin.modules.ai.controller;

import com.epilogue.admin.common.foundation.TableDataInfo;
import com.epilogue.admin.common.security.TokenService;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.modules.ai.service.AiFileAnalysisHistoryService;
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
 * AI 文件分析历史控制器集成测试
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class AiFileAnalysisHistoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AiFileAnalysisHistoryService historyService;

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
    @DisplayName("查询文件分析历史列表 - 成功")
    void list_success() throws Exception {
        mockAuth();
        when(historyService.listPage(any())).thenReturn(
                new TableDataInfo(1L, Collections.emptyList()));

        mockMvc.perform(get("/api/ai/file-history/list")
                        .header("Authorization", AUTH_HEADER)
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1));
    }

    @Test
    @DisplayName("删除单条文件分析历史 - 成功")
    void delete_success() throws Exception {
        mockAuth();
        doNothing().when(historyService).delete(1L);

        mockMvc.perform(delete("/api/ai/file-history/1")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("清空文件分析历史 - 成功")
    void clear_success() throws Exception {
        mockAuth();
        doNothing().when(historyService).clear();

        mockMvc.perform(delete("/api/ai/file-history/clear")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
