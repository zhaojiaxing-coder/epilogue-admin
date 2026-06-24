package com.epilogue.admin.modules.system.controller;

import com.epilogue.admin.common.security.TokenService;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.modules.system.model.DictData;
import com.epilogue.admin.modules.system.model.DictType;
import com.epilogue.admin.modules.system.service.DictService;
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
 * 字典管理控制器集成测试
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class SysDictControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private DictService dictService;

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

    // ---- 字典类型 ----

    @Test
    @DisplayName("查询字典类型列表 - 成功")
    void typeList_success() throws Exception {
        mockAuth();
        when(dictService.listTypes()).thenReturn(Collections.singletonList(
                DictType.create("用户状态", "user_status")));

        mockMvc.perform(get("/api/system/dict/type/list")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].dictType").value("user_status"));
    }

    @Test
    @DisplayName("新增字典类型 - 成功")
    void createType_success() throws Exception {
        mockAuth();
        doNothing().when(dictService).createType(any(DictType.class));

        DictType type = DictType.create("用户状态", "user_status");

        mockMvc.perform(post("/api/system/dict/type")
                        .header("Authorization", AUTH_HEADER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(type)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("更新字典类型 - 成功")
    void updateType_success() throws Exception {
        mockAuth();
        doNothing().when(dictService).updateType(any(DictType.class));

        DictType type = DictType.create("用户状态", "user_status");
        type.setId(1L);

        mockMvc.perform(put("/api/system/dict/type")
                        .header("Authorization", AUTH_HEADER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(type)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("删除字典类型 - 成功")
    void deleteType_success() throws Exception {
        mockAuth();
        doNothing().when(dictService).deleteType(1L);

        mockMvc.perform(delete("/api/system/dict/type/1")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    // ---- 字典数据 ----

    @Test
    @DisplayName("根据类型查询字典数据 - 成功")
    void dataByType_success() throws Exception {
        mockAuth();
        when(dictService.listDataByType("user_status")).thenReturn(Collections.singletonList(
                DictData.create("user_status", "正常", "0", 1)));

        mockMvc.perform(get("/api/system/dict/data/user_status")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].label").value("正常"));
    }

    @Test
    @DisplayName("查询字典数据列表 - 成功")
    void dataList_success() throws Exception {
        mockAuth();
        when(dictService.listAllData()).thenReturn(Collections.singletonList(
                DictData.create("user_status", "正常", "0", 1)));

        mockMvc.perform(get("/api/system/dict/data/list")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("新增字典数据 - 成功")
    void createData_success() throws Exception {
        mockAuth();
        doNothing().when(dictService).createData(any(DictData.class));

        DictData data = DictData.create("user_status", "正常", "0", 1);

        mockMvc.perform(post("/api/system/dict/data")
                        .header("Authorization", AUTH_HEADER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(data)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("更新字典数据 - 成功")
    void updateData_success() throws Exception {
        mockAuth();
        doNothing().when(dictService).updateData(any(DictData.class));

        DictData data = DictData.create("user_status", "正常", "0", 1);
        data.setId(1L);

        mockMvc.perform(put("/api/system/dict/data")
                        .header("Authorization", AUTH_HEADER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(data)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("删除字典数据 - 成功")
    void deleteData_success() throws Exception {
        mockAuth();
        doNothing().when(dictService).deleteData(1L);

        mockMvc.perform(delete("/api/system/dict/data/1")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
