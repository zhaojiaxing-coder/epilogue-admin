package com.epilogue.admin.context.system.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 菜单领域模型
 *
 * @author epilogue
 */
@Getter
@Setter
public class Menu implements Serializable {

    private Long id;
    private Long parentId;
    private String title;
    private String path;
    private String component;
    private String icon;
    private Integer sort;
    private Boolean hidden;
    private MenuStatus status;
    private LocalDateTime createTime;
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
