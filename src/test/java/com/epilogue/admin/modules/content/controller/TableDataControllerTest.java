package com.epilogue.admin.modules.content.controller;

import com.epilogue.admin.common.security.TokenService;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.modules.content.dto.TableDataQuery;
import com.epilogue.admin.modules.content.model.TableData;
import com.epilogue.admin.modules.content.service.TableDataService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 业务数据控制器集成测试
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class TableDataControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TableDataService tableDataService;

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
    @DisplayName("分页列表查询 - 成功")
    void list_success() throws Exception {
        mockAuth();
        com.baomidou.mybatisplus.core.metadata.IPage<TableData> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, 10);
        page.setRecords(Arrays.asList(createTableData()));
        page.setTotal(1);
        when(tableDataService.listPage(any(TableDataQuery.class))).thenReturn(page);

        mockMvc.perform(get("/api/table/list")
                        .header("Authorization", AUTH_HEADER)
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1));
    }

    @Test
    @DisplayName("查询单条记录 - 成功")
    void getById_success() throws Exception {
        mockAuth();
        when(tableDataService.getById(1L)).thenReturn(createTableData());

        mockMvc.perform(get("/api/table/1")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("测试数据"));
    }

    @Test
    @DisplayName("查询单条记录 - 不存在")
    void getById_notFound() throws Exception {
        mockAuth();
        when(tableDataService.getById(99L)).thenReturn(null);

        mockMvc.perform(get("/api/table/99")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404001));
    }

    @Test
    @DisplayName("新增记录 - 成功")
    void create_success() throws Exception {
        mockAuth();
        doNothing().when(tableDataService).create(any(TableData.class));

        TableData data = createTableData();

        mockMvc.perform(post("/api/table")
                        .header("Authorization", AUTH_HEADER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(data)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("编辑记录 - 成功")
    void update_success() throws Exception {
        mockAuth();
        doNothing().when(tableDataService).update(any(TableData.class));

        TableData data = createTableData();

        mockMvc.perform(put("/api/table")
                        .header("Authorization", AUTH_HEADER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(data)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("删除记录 - 成功")
    void delete_success() throws Exception {
        mockAuth();
        doNothing().when(tableDataService).delete(1L);

        mockMvc.perform(delete("/api/table/1")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("批量删除 - 成功")
    void batchDelete_success() throws Exception {
        mockAuth();
        doNothing().when(tableDataService).delete(anyLong());

        mockMvc.perform(delete("/api/table/batch")
                        .header("Authorization", AUTH_HEADER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[1, 2, 3]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    private TableData createTableData() {
        TableData data = TableData.create("测试数据", "A类",
                new BigDecimal("100.00"), "已完成", LocalDate.now());
        data.setId(1L);
        return data;
    }
}
