package com.epilogue.admin.controller.system;

import com.epilogue.admin.common.core.domain.AjaxResult;
import com.epilogue.admin.context.auth.application.AuthApplicationService;
import com.epilogue.admin.context.auth.application.command.LoginCommand;
import com.epilogue.admin.context.auth.application.query.UserProfileQuery;
import com.epilogue.admin.context.auth.domain.model.User;
import com.epilogue.admin.context.auth.domain.model.UserId;
import com.epilogue.admin.context.auth.domain.model.UserStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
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
 * 登录接口测试 — 使用 DDD AuthApplicationService
 *
 * @author epilogue
 */
@SpringBootTest
@AutoConfigureMockMvc
class SysLoginControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthApplicationService authApplicationService;

    private AuthApplicationService.LoginResult mockLoginResult;

    @BeforeEach
    void setUp() {
        User user = User.create("admin", "$2a$10$encoded", "系统管理员");
        user.setId(UserId.of(1L));
        user.setEmail("admin@example.com");
        user.setPhone("13800000000");
        UserProfileQuery profile = new UserProfileQuery(user);
        mockLoginResult = new AuthApplicationService.LoginResult("test-token-uuid", profile);
    }

    @Test
    @DisplayName("登录成功 — 正确的用户名和密码")
    void loginSuccess() throws Exception {
        LoginCommand command = new LoginCommand("admin", "admin123");

        when(authApplicationService.login(any(LoginCommand.class), anyString()))
                .thenReturn(mockLoginResult);

        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").value("test-token-uuid"))
                .andExpect(jsonPath("$.data.userInfo.username").value("admin"))
                .andExpect(jsonPath("$.data.userInfo.nickname").value("系统管理员"));
    }

    @Test
    @DisplayName("登录失败 — 错误的密码")
    void loginFailWrongPassword() throws Exception {
        LoginCommand command = new LoginCommand("admin", "wrong");

        when(authApplicationService.login(any(LoginCommand.class), anyString()))
                .thenThrow(new IllegalArgumentException("用户名或密码错误"));

        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.msg").value("用户名或密码错误"));
    }

    @Test
    @DisplayName("登录失败 — 用户名为空")
    void loginFailEmptyUsername() throws Exception {
        LoginCommand command = new LoginCommand("", "admin123");

        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }
}
