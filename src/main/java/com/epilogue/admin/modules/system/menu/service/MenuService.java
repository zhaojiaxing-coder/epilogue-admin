package com.epilogue.admin.modules.system.menu.service;

import com.epilogue.admin.modules.system.menu.model.Menu;

import java.util.List;

/**
 * 菜单服务接口
 *
 * @author epilogue
 */
public interface MenuService {

    List<Menu> getRoutes();

    List<Menu> getRoutes(String role);

    List<Menu> listAll();

    void create(Menu menu);

    void update(Menu menu);

    void delete(Long id);
}
