package com.epilogue.admin.modules.system.controller;

import com.epilogue.admin.common.security.TokenService;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.modules.system.model.Menu;
import com.epilogue.admin.modules.system.model.MenuStatus;
import com.epilogue.admin.modules.system.service.MenuService;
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
 * 菜单管理控制器集成测试
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class SysMenuControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private MenuService menuService;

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
    @DisplayName("获取当前用户菜单路由 - 成功")
    void routes_success() throws Exception {
        mockAuth();
        when(menuService.getRoutes("系统管理员")).thenReturn(Collections.singletonList(
                createMenu("工作台", "/dashboard", "DashboardView", "dashboard", 1)));

        mockMvc.perform(get("/api/system/menu/routes")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].path").value("/dashboard"));
    }

    @Test
    @DisplayName("查询菜单列表 - 成功")
    void list_success() throws Exception {
        mockAuth();
        when(menuService.listAll()).thenReturn(Arrays.asList(
                createMenu("工作台", "/dashboard", "DashboardView", "dashboard", 1),
                createMenu("系统管理", "/system", "SystemView", "setting", 2)));

        mockMvc.perform(get("/api/system/menu/list")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("新增菜单 - 成功")
    void create_success() throws Exception {
        mockAuth();
        doNothing().when(menuService).create(any(Menu.class));

        Menu menu = createMenu("测试菜单", "/test", "TestView", "test", 3);

        mockMvc.perform(post("/api/system/menu")
                        .header("Authorization", AUTH_HEADER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(menu)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("更新菜单 - 成功")
    void update_success() throws Exception {
        mockAuth();
        doNothing().when(menuService).update(any(Menu.class));

        Menu menu = createMenu("测试菜单", "/test", "TestView", "test", 3);
        menu.setId(1L);

        mockMvc.perform(put("/api/system/menu")
                        .header("Authorization", AUTH_HEADER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(menu)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("删除菜单 - 成功")
    void delete_success() throws Exception {
        mockAuth();
        doNothing().when(menuService).delete(1L);

        mockMvc.perform(delete("/api/system/menu/1")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    private Menu createMenu(String title, String path, String component, String icon, Integer sort) {
        Menu menu = Menu.create(title, path, component, icon, sort);
        menu.setId(1L);
        menu.setStatus(MenuStatus.ACTIVE);
        return menu;
    }
}
