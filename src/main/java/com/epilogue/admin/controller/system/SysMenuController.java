package com.epilogue.admin.controller.system;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.core.domain.AjaxResult;
import com.epilogue.admin.entity.SysMenu;
import com.epilogue.admin.mapper.SysMenuMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 系统菜单接口 */
@Tag(name = "菜单管理", description = "前端动态菜单接口")
@RestController
@RequestMapping("/api/system/menu")
public class SysMenuController {

    @Autowired
    private SysMenuMapper sysMenuMapper;

    @Operation(summary = "获取当前用户菜单")
    @GetMapping("/routes")
    public AjaxResult routes() {
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysMenu::getStatus, "0").orderByAsc(SysMenu::getSort).orderByAsc(SysMenu::getId);
        List<SysMenu> menus = sysMenuMapper.selectList(wrapper);
        return AjaxResult.success(menus);
    }

    @Operation(summary = "查询菜单列表")
    @GetMapping("/list")
    public AjaxResult list() {
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(SysMenu::getSort).orderByAsc(SysMenu::getId);
        return AjaxResult.success(sysMenuMapper.selectList(wrapper));
    }

    @Operation(summary = "新增菜单")
    @OperationLog(title = "菜单管理", businessType = "CREATE")
    @PostMapping
    public AjaxResult create(@RequestBody SysMenu menu) {
        sysMenuMapper.insert(menu);
        return AjaxResult.success();
    }

    @Operation(summary = "更新菜单")
    @OperationLog(title = "菜单管理", businessType = "UPDATE")
    @PutMapping
    public AjaxResult update(@RequestBody SysMenu menu) {
        sysMenuMapper.updateById(menu);
        return AjaxResult.success();
    }

    @Operation(summary = "删除菜单")
    @OperationLog(title = "菜单管理", businessType = "DELETE")
    @DeleteMapping("/{id}")
    public AjaxResult delete(@PathVariable Long id) {
        sysMenuMapper.deleteById(id);
        return AjaxResult.success();
    }
}
