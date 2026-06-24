package com.epilogue.admin.modules.auth.controller;

import com.epilogue.admin.modules.auth.dto.LoginRequest;
import com.epilogue.admin.modules.auth.dto.UserProfileResponse;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.modules.auth.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 登录控制器集成测试
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthService authService;

    @Test
    @DisplayName("登录成功 - 返回 token 和用户信息")
    void login_success() throws Exception {
        // given
        LoginRequest request = new LoginRequest("admin", "admin123");
        User user = createTestUser();
        UserProfileResponse profile = new UserProfileResponse(user);
        AuthService.LoginResult result = new AuthService.LoginResult("test-token-123", profile);

        when(authService.login(any(LoginRequest.class), anyString())).thenReturn(result);

        // when & then
        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").value("test-token-123"))
                .andExpect(jsonPath("$.data.userInfo.username").value("admin"));
    }

    @Test
    @DisplayName("登录失败 - 用户名密码错误")
    void login_failure_badCredentials() throws Exception {
        // given
        LoginRequest request = new LoginRequest("admin", "wrong-password");
        when(authService.login(any(LoginRequest.class), anyString()))
                .thenThrow(new IllegalArgumentException("用户名或密码错误"));

        // when & then
        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500001));
    }

    @Test
    @DisplayName("登录失败 - 参数校验失败（用户名为空）")
    void login_validation_failure() throws Exception {
        // given
        LoginRequest request = new LoginRequest("", "admin123");

        // when & then
        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400002));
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
