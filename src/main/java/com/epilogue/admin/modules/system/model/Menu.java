package com.epilogue.admin.modules.system.model;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 菜单模型，映射 sys_menu 表。
 *
 * @author epilogue
 */
@Getter
@Setter
@Schema(description = "系统菜单")
@TableName("sys_menu")
public class Menu implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "菜单 ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "父菜单 ID")
    private Long parentId;

    @Schema(description = "菜单标题", example = "系统管理")
    @NotBlank(message = "菜单标题不能为空")
    @Size(max = 100, message = "菜单标题长度不能超过 100 个字符")
    private String title;

    @Schema(description = "路由路径", example = "/system")
    @NotBlank(message = "路由路径不能为空")
    @Size(max = 200, message = "路由路径长度不能超过 200 个字符")
    private String path;

    @Schema(description = "前端组件路径", example = "system/ConfigView")
    @Size(max = 200, message = "组件路径长度不能超过 200 个字符")
    private String component;

    @Schema(description = "图标")
    @Size(max = 100, message = "图标长度不能超过 100 个字符")
    private String icon;

    @Schema(description = "排序", example = "0")
    @Min(value = 0, message = "排序不能小于 0")
    private Integer sort;

    @Schema(description = "是否隐藏")
    private Boolean hidden;

    @Schema(description = "菜单状态")
    private MenuStatus status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    public Menu() {}

    public static Menu create(String title, String path, String component, String icon, Integer sort) {
        Menu menu = new Menu();
        menu.title = title;
        menu.path = path;
        menu.component = component;
        menu.icon = icon;
        menu.sort = sort != null ? sort : 0;
        menu.hidden = false;
        menu.status = MenuStatus.ACTIVE;
        menu.createTime = LocalDateTime.now();
        menu.updateTime = LocalDateTime.now();
        return menu;
    }

    public void setParent(Long parentId) {
        this.parentId = parentId;
        this.updateTime = LocalDateTime.now();
    }

    public void update(String title, String path, String component, String icon, Integer sort) {
        this.title = title;
        this.path = path;
        this.component = component;
        this.icon = icon;
        this.sort = sort != null ? sort : this.sort;
        this.updateTime = LocalDateTime.now();
    }

    public void disable() {
        this.status = MenuStatus.DISABLED;
        this.updateTime = LocalDateTime.now();
    }

    public void enable() {
        this.status = MenuStatus.ACTIVE;
        this.updateTime = LocalDateTime.now();
    }

    public boolean isActive() { return status == MenuStatus.ACTIVE; }

}
