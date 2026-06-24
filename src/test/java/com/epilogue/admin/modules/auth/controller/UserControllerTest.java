package com.epilogue.admin.modules.auth.controller;

import com.epilogue.admin.common.foundation.TableDataInfo;
import com.epilogue.admin.common.security.TokenService;
import com.epilogue.admin.modules.auth.dto.UserRequest;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.modules.auth.service.AuthService;
import com.epilogue.admin.modules.auth.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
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
 * 用户管理控制器集成测试
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private TokenService tokenService;

    private static final String TEST_TOKEN = "test-token-123";
    private static final String AUTH_HEADER = "Bearer test-token-123";

    private void mockAuth() {
        User user = createTestUser();
        when(tokenService.extractToken(AUTH_HEADER)).thenReturn(TEST_TOKEN);
        when(tokenService.validateToken(TEST_TOKEN)).thenReturn(Optional.of(user));
        doNothing().when(tokenService).refreshToken(TEST_TOKEN);
    }

    @Test
    @DisplayName("获取当前用户信息 - 成功")
    void getInfo_success() throws Exception {
        // given
        mockAuth();
        User user = createTestUser();
        when(authService.getCurrentUser(anyLong())).thenReturn(new com.epilogue.admin.modules.auth.dto.UserProfileResponse(user));

        // when & then
        mockMvc.perform(get("/api/user/info")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("admin"));
    }

    @Test
    @DisplayName("用户分页列表 - 成功")
    void list_success() throws Exception {
        // given
        mockAuth();
        TableDataInfo tableData = new TableDataInfo(1L, Collections.singletonList(createTestUser()));
        when(userService.listPage(any())).thenReturn(tableData);

        // when & then
        mockMvc.perform(get("/api/user/list")
                        .header("Authorization", AUTH_HEADER)
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1));
    }

    @Test
    @DisplayName("新增用户 - 成功")
    void add_success() throws Exception {
        // given
        mockAuth();
        UserRequest request = new UserRequest();
        request.setUsername("testuser");
        request.setPassword("123456");
        request.setNickname("测试用户");
        doNothing().when(userService).add(any(UserRequest.class));

        // when & then
        mockMvc.perform(post("/api/user")
                        .header("Authorization", AUTH_HEADER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("success"));
    }

    @Test
    @DisplayName("编辑用户 - 成功")
    void edit_success() throws Exception {
        // given
        mockAuth();
        UserRequest request = new UserRequest();
        request.setUsername("testuser");
        request.setNickname("更新昵称");
        doNothing().when(userService).edit(anyLong(), any(UserRequest.class));

        // when & then
        mockMvc.perform(put("/api/user/1")
                        .header("Authorization", AUTH_HEADER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("success"));
    }

    @Test
    @DisplayName("删除用户 - 成功")
    void delete_success() throws Exception {
        // given
        mockAuth();
        doNothing().when(userService).delete(anyLong());

        // when & then
        mockMvc.perform(delete("/api/user/2")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("success"));
    }

    @Test
    @DisplayName("重置密码 - 成功")
    void resetPassword_success() throws Exception {
        // given
        mockAuth();
        doNothing().when(userService).resetPassword(anyLong());

        // when & then
        mockMvc.perform(put("/api/user/1/reset-password")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("success"));
    }

    @Test
    @DisplayName("切换用户状态 - 成功")
    void toggleStatus_success() throws Exception {
        // given
        mockAuth();
        when(userService.toggleStatus(anyLong())).thenReturn("已停用");

        // when & then
        mockMvc.perform(put("/api/user/1/status")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value("已停用"));
    }

    private User createTestUser() {
        User user = User.create("admin", "encoded-password", "管理员");
        user.setId(1L);
        user.setEmail("admin@example.com");
        user.setPhone("13800138000");
        user.setRole("系统管理员");
        return user;
    }
}
