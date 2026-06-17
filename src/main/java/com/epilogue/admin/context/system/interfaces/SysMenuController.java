package com.epilogue.admin.context.system.interfaces;

import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.core.domain.AjaxResult;
import com.epilogue.admin.common.utils.SecurityUtils;
import com.epilogue.admin.context.auth.domain.model.User;
import com.epilogue.admin.context.system.application.MenuApplicationService;
import com.epilogue.admin.context.system.domain.model.Menu;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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

    private final MenuApplicationService menuApplicationService;

    public SysMenuController(MenuApplicationService menuApplicationService) {
        this.menuApplicationService = menuApplicationService;
    }

    @Operation(summary = "获取当前用户菜单")
    @GetMapping("/routes")
    public AjaxResult routes() {
        User user = SecurityUtils.getLoginUser();
        String role = user != null ? user.getRole() : "普通用户";
        List<Menu> menus = menuApplicationService.getRoutes(role);
        return AjaxResult.success(menus);
    }

    @Operation(summary = "查询菜单列表")
    @GetMapping("/list")
    public AjaxResult list() {
        return AjaxResult.success(menuApplicationService.listAll());
    }

    @Operation(summary = "新增菜单")
    @OperationLog(title = "菜单管理", businessType = "CREATE")
    @PostMapping
    public AjaxResult create(@RequestBody Menu menu) {
        menuApplicationService.create(menu);
        return AjaxResult.success();
    }

    @Operation(summary = "更新菜单")
    @OperationLog(title = "菜单管理", businessType = "UPDATE")
    @PutMapping
    public AjaxResult update(@RequestBody Menu menu) {
        menuApplicationService.update(menu);
        return AjaxResult.success();
    }

    @Operation(summary = "删除菜单")
    @OperationLog(title = "菜单管理", businessType = "DELETE")
    @DeleteMapping("/{id}")
    public AjaxResult delete(@PathVariable Long id) {
        menuApplicationService.delete(id);
        return AjaxResult.success();
    }
}
