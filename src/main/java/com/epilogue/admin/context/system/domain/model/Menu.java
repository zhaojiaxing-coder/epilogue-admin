package com.epilogue.admin.context.system.domain.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 菜单领域模型
 *
 * @author epilogue
 */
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

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public String getComponent() { return component; }
    public void setComponent(String component) { this.component = component; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public Integer getSort() { return sort; }
    public void setSort(Integer sort) { this.sort = sort; }
    public Boolean getHidden() { return hidden; }
    public void setHidden(Boolean hidden) { this.hidden = hidden; }
    public MenuStatus getStatus() { return status; }
    public void setStatus(MenuStatus status) { this.status = status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
