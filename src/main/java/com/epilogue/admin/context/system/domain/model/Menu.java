package com.epilogue.admin.context.system.domain.model;

import com.epilogue.admin.shared.domain.AggregateRoot;
import com.epilogue.admin.shared.domain.Identifier;

import java.time.LocalDateTime;

/**
 * 菜单聚合根
 *
 * @author epilogue
 */
public class Menu extends AggregateRoot<Menu.MenuId> {

    private MenuId id;
    private MenuId parentId;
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

    public void setParent(MenuId parentId) {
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

    @Override
    public MenuId getId() { return id; }
    public void setId(MenuId id) { this.id = id; }
    public MenuId getParentId() { return parentId; }
    public String getTitle() { return title; }
    public String getPath() { return path; }
    public String getComponent() { return component; }
    public String getIcon() { return icon; }
    public Integer getSort() { return sort; }
    public Boolean getHidden() { return hidden; }
    public MenuStatus getStatus() { return status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }

    public void setTitle(String title) { this.title = title; }
    public void setPath(String path) { this.path = path; }
    public void setComponent(String component) { this.component = component; }
    public void setIcon(String icon) { this.icon = icon; }
    public void setSort(Integer sort) { this.sort = sort; }
    public void setHidden(Boolean hidden) { this.hidden = hidden; }
    public void setStatus(MenuStatus status) { this.status = status; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    public static class MenuId extends Identifier {
        public MenuId(String value) { super(value); }
        public static MenuId of(Long id) { return new MenuId(String.valueOf(id)); }
        public Long toLong() { return Long.valueOf(getValue()); }
    }

    public enum MenuStatus {
        ACTIVE("0"), DISABLED("1");
        private final String code;
        MenuStatus(String code) { this.code = code; }
        public String getCode() { return code; }
        public static MenuStatus fromCode(String code) {
            for (MenuStatus s : values()) if (s.code.equals(code)) return s;
            throw new IllegalArgumentException("未知菜单状态: " + code);
        }
    }
}
