package com.epilogue.admin.modules.system.service;

import com.epilogue.admin.modules.system.service.impl.MenuServiceImpl;

import com.epilogue.admin.modules.system.mapper.MenuMapper;
import com.epilogue.admin.modules.system.model.Menu;
import com.epilogue.admin.modules.system.model.MenuStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 菜单服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class MenuServiceImplTest {

    @Mock
    private MenuMapper menuMapper;

    @InjectMocks
    private MenuServiceImpl menuService;

    private Menu adminMenu;
    private Menu userMenu;

    @BeforeEach
    void setUp() {
        adminMenu = Menu.create("操作日志", "/operation-log", "OperationLogView", "log", 1);
        adminMenu.setId(1L);

        userMenu = Menu.create("工作台", "/dashboard", "DashboardView", "dashboard", 2);
        userMenu.setId(2L);
    }

    @Test
    @DisplayName("查询全部路由 - 无角色限制")
    void getRoutes_noRole() {
        when(menuMapper.selectList(any())).thenReturn(Arrays.asList(adminMenu, userMenu));

        List<Menu> result = menuService.getRoutes();

        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("查询路由 - 系统管理员")
    void getRoutes_admin() {
        when(menuMapper.selectList(any())).thenReturn(Arrays.asList(adminMenu, userMenu));

        List<Menu> result = menuService.getRoutes("系统管理员");

        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(m -> "/operation-log".equals(m.getPath())));
    }

    @Test
    @DisplayName("查询路由 - 普通用户过滤管理员菜单")
    void getRoutes_normalUser() {
        when(menuMapper.selectList(any())).thenReturn(Arrays.asList(adminMenu, userMenu));

        List<Menu> result = menuService.getRoutes("普通用户");

        assertEquals(1, result.size());
        assertEquals("/dashboard", result.get(0).getPath());
    }

    @Test
    @DisplayName("查询全部菜单列表")
    void listAll() {
        when(menuMapper.selectList(any())).thenReturn(Collections.singletonList(userMenu));

        List<Menu> result = menuService.listAll();

        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("新增菜单")
    void create() {
        when(menuMapper.insert(any(Menu.class))).thenReturn(1);

        menuService.create(userMenu);

        verify(menuMapper).insert(userMenu);
    }

    @Test
    @DisplayName("更新菜单")
    void update() {
        when(menuMapper.updateById(any(Menu.class))).thenReturn(1);

        menuService.update(userMenu);

        verify(menuMapper).updateById(userMenu);
    }

    @Test
    @DisplayName("删除菜单")
    void delete() {
        when(menuMapper.deleteById(1L)).thenReturn(1);

        menuService.delete(1L);

        verify(menuMapper).deleteById(1L);
    }
}
