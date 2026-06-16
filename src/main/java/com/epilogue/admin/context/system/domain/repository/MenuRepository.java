package com.epilogue.admin.context.system.domain.repository;

import com.epilogue.admin.context.system.domain.model.Menu;
import com.epilogue.admin.context.system.domain.model.Menu.MenuId;

import java.util.List;
import java.util.Optional;

/**
 * 菜单仓储接口
 *
 * @author epilogue
 */
public interface MenuRepository {

    Optional<Menu> findById(MenuId id);

    List<Menu> findAll();

    List<Menu> findActive();

    void save(Menu menu);

    void deleteById(MenuId id);
}
