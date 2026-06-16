package com.epilogue.admin.context.system.domain.repository;

import com.epilogue.admin.context.system.domain.model.Menu;

import java.util.List;
import java.util.Optional;

/**
 * 菜单仓储接口
 *
 * @author epilogue
 */
public interface MenuRepository {

    Optional<Menu> findById(Long id);

    List<Menu> findAll();

    List<Menu> findActive();

    void save(Menu menu);

    void deleteById(Long id);
}
