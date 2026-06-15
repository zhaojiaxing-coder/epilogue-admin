package com.epilogue.admin.controller.system;

import com.epilogue.admin.common.core.domain.AjaxResult;
import com.epilogue.admin.dto.LoginBody;
import com.epilogue.admin.entity.SysUser;
import com.epilogue.admin.mapper.SysOperationLogMapper;
import com.epilogue.admin.security.service.TokenService;
import com.epilogue.admin.service.system.ISysUserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 登录接口测试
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

    @MockBean
    private ISysUserService sysUserService;

    @MockBean
    private TokenService tokenService;

    @MockBean
    private SysOperationLogMapper operationLogMapper;

    private SysUser mockUser;

    @BeforeEach
    void setUp() {
        mockUser = new SysUser();
        mockUser.setId(1L);
        mockUser.setUsername("admin");
        mockUser.setNickname("系统管理员");
        mockUser.setEmail("admin@example.com");
        mockUser.setPhone("13800000000");
        mockUser.setStatus("0");
    }

    @Test
    @DisplayName("登录成功 — 正确的用户名和密码")
    void loginSuccess() throws Exception {
        LoginBody loginBody = new LoginBody();
        loginBody.setUsername("admin");
        loginBody.setPassword("admin123");

        when(sysUserService.login("admin", "admin123")).thenReturn(mockUser);
        when(tokenService.createToken(any(SysUser.class))).thenReturn("test-token-uuid");

        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginBody)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").value("test-token-uuid"))
                .andExpect(jsonPath("$.data.userInfo.username").value("admin"))
                .andExpect(jsonPath("$.data.userInfo.nickname").value("系统管理员"));
    }

    @Test
    @DisplayName("登录失败 — 错误的密码")
    void loginFailWrongPassword() throws Exception {
        LoginBody loginBody = new LoginBody();
        loginBody.setUsername("admin");
        loginBody.setPassword("wrong");

        when(sysUserService.login("admin", "wrong")).thenReturn(null);

        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginBody)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.msg").value("用户名或密码错误"));
    }

    @Test
    @DisplayName("登录失败 — 用户名为空")
    void loginFailEmptyUsername() throws Exception {
        LoginBody loginBody = new LoginBody();
        loginBody.setUsername("");
        loginBody.setPassword("admin123");

        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginBody)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }
}
