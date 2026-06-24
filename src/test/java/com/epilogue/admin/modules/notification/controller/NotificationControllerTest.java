package com.epilogue.admin.modules.notification.controller;

import com.epilogue.admin.common.security.TokenService;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.modules.notification.model.Notification;
import com.epilogue.admin.modules.notification.service.NotificationService;
import com.epilogue.admin.modules.notification.service.NotificationSseService;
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
 * 通知控制器集成测试
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private NotificationService notificationService;

    @MockitoBean
    private NotificationSseService notificationSseService;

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
    @DisplayName("获取通知列表 - 成功")
    void list_success() throws Exception {
        mockAuth();
        when(notificationService.listByUser(anyLong())).thenReturn(
                Collections.singletonList(Notification.create("系统通知", "内容", "INFO", null, 1L)));

        mockMvc.perform(get("/api/notification/list")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].title").value("系统通知"));
    }

    @Test
    @DisplayName("获取未读数量 - 成功")
    void unreadCount_success() throws Exception {
        mockAuth();
        when(notificationService.countUnread(anyLong())).thenReturn(5);

        mockMvc.perform(get("/api/notification/unread-count")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.count").value(5));
    }

    @Test
    @DisplayName("标记已读 - 成功")
    void markAsRead_success() throws Exception {
        mockAuth();
        doNothing().when(notificationService).markAsRead(anyLong(), anyLong());

        mockMvc.perform(put("/api/notification/read/1")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("全部已读 - 成功")
    void markAllAsRead_success() throws Exception {
        mockAuth();
        doNothing().when(notificationService).markAllAsRead(anyLong());

        mockMvc.perform(put("/api/notification/read-all")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
