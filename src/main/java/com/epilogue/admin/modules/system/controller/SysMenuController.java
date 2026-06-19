package com.epilogue.admin.modules.system.controller;

import com.epilogue.admin.common.log.OperationLog;
import com.epilogue.admin.common.log.BusinessType;
import com.epilogue.admin.common.foundation.RoleConstants;
import com.epilogue.admin.common.foundation.ApiResponse;
import com.epilogue.admin.common.util.SecurityUtils;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.modules.system.model.Menu;
import com.epilogue.admin.modules.system.service.MenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统菜单接口
 *
 * @author epilogue
 */
@Tag(name = "菜单管理", description = "前端动态菜单接口")
@RestController
@RequestMapping("/api/system/menu")
public class SysMenuController {

    private final MenuService menuService;

    public SysMenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @Operation(summary = "获取当前用户菜单")
    @GetMapping("/routes")
    public ApiResponse routes() {
        User user = SecurityUtils.getLoginUser();
        String role = user != null ? user.getRole() : RoleConstants.NORMAL_USER;
        List<Menu> menus = menuService.getRoutes(role);
        return ApiResponse.success(menus);
    }

    @Operation(summary = "查询菜单列表")
    @GetMapping("/list")
    public ApiResponse list() {
        SecurityUtils.requireAdmin();
        return ApiResponse.success(menuService.listAll());
    }

    @Operation(summary = "新增菜单")
    @OperationLog(title = "菜单管理", businessType = BusinessType.CREATE)
    @PostMapping
    public ApiResponse create(@Valid @RequestBody Menu menu) {
        SecurityUtils.requireAdmin();
        menuService.create(menu);
        return ApiResponse.success();
    }

    @Operation(summary = "更新菜单")
    @OperationLog(title = "菜单管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public ApiResponse update(@Valid @RequestBody Menu menu) {
        SecurityUtils.requireAdmin();
        menuService.update(menu);
        return ApiResponse.success();
    }

    @Operation(summary = "删除菜单")
    @OperationLog(title = "菜单管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public ApiResponse delete(@PathVariable Long id) {
        SecurityUtils.requireAdmin();
        menuService.delete(id);
        return ApiResponse.success();
    }
}
