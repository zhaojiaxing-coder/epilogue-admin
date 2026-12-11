package com.epilogue.admin.modules.system.controller;

import com.epilogue.admin.common.foundation.TableDataInfo;
import com.epilogue.admin.common.security.TokenService;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.modules.system.model.Config;
import com.epilogue.admin.modules.system.service.ConfigService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 参数配置控制器集成测试
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class SysConfigControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ConfigService configService;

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
    @DisplayName("查询参数列表 - 成功")
    void list_success() throws Exception {
        mockAuth();
        when(configService.listPage(any())).thenReturn(new TableDataInfo(1, Collections.singletonList(
                Config.create("站点名称", "site.name", "Epilogue", "Y"))));

        mockMvc.perform(get("/api/system/config/list")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.rows[0].configKey").value("site.name"));
    }

    @Test
    @DisplayName("根据键名查询 - 成功")
    void getByKey_success() throws Exception {
        mockAuth();
        when(configService.getValueByKey("site.name")).thenReturn("Epilogue Admin");

        mockMvc.perform(get("/api/system/config/key/site.name")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value("Epilogue Admin"));
    }

    @Test
    @DisplayName("新增参数 - 成功")
    void create_success() throws Exception {
        mockAuth();
        doNothing().when(configService).create(any(Config.class));

        Config config = Config.create("站点名称", "site.name", "Epilogue", "Y");

        mockMvc.perform(post("/api/system/config")
                        .header("Authorization", AUTH_HEADER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(config)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("更新参数 - 成功")
    void update_success() throws Exception {
        mockAuth();
        doNothing().when(configService).update(any(Config.class));

        Config config = Config.create("站点名称", "site.name", "Updated", "Y");
        config.setId(1L);

        mockMvc.perform(put("/api/system/config")
                        .header("Authorization", AUTH_HEADER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(config)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("删除参数 - 成功")
    void delete_success() throws Exception {
        mockAuth();
        doNothing().when(configService).delete(1L);

        mockMvc.perform(delete("/api/system/config/1")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
