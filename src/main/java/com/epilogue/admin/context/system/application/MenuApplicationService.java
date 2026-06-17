package com.epilogue.admin.context.system.application;

import com.epilogue.admin.context.system.domain.model.Menu;

import java.util.List;

/**
 * 菜单应用服务接口
 *
 * @author epilogue
 */
public interface MenuApplicationService {

    List<Menu> getRoutes();

    List<Menu> getRoutes(String role);

    List<Menu> listAll();

    void create(Menu menu);

    void update(Menu menu);

    void delete(Long id);
}
