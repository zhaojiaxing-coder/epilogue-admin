package com.epilogue.admin.modules.system.menu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.epilogue.admin.modules.system.menu.mapper.MenuMapper;
import com.epilogue.admin.modules.system.menu.model.Menu;
import com.epilogue.admin.modules.system.menu.model.MenuStatus;
import com.epilogue.admin.modules.system.menu.service.MenuService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 菜单服务实现
 *
 * @author epilogue
 */
@Service
public class MenuServiceImpl implements MenuService {

    private static final Set<String> ADMIN_ONLY_PATHS = Set.of(
        "/operation-log", "/dict", "/config"
    );

    private final MenuMapper menuMapper;

    public MenuServiceImpl(MenuMapper menuMapper) {
        this.menuMapper = menuMapper;
    }

    @Override
    @Cacheable(value = "menus", key = "'routes'")
    public List<Menu> getRoutes() {
        LambdaQueryWrapper<Menu> w = new LambdaQueryWrapper<>();
        w.eq(Menu::getStatus, MenuStatus.ACTIVE)
         .orderByAsc(Menu::getSort).orderByAsc(Menu::getId);
        return menuMapper.selectList(w);
    }

    @Override
    @Cacheable(value = "menus", key = "'routes:' + #role")
    public List<Menu> getRoutes(String role) {
        LambdaQueryWrapper<Menu> w = new LambdaQueryWrapper<>();
        w.eq(Menu::getStatus, MenuStatus.ACTIVE)
         .orderByAsc(Menu::getSort).orderByAsc(Menu::getId);
        List<Menu> all = menuMapper.selectList(w);
        if ("超级管理员".equals(role)) {
            return all;
        }
        return all.stream()
            .filter(m -> !ADMIN_ONLY_PATHS.contains(m.getPath()))
            .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "menus", key = "'all'")
    public List<Menu> listAll() {
        LambdaQueryWrapper<Menu> w = new LambdaQueryWrapper<>();
        w.orderByAsc(Menu::getSort).orderByAsc(Menu::getId);
        return menuMapper.selectList(w);
    }

    @Override
    @Transactional
    @CacheEvict(value = "menus", allEntries = true)
    public void create(Menu menu) {
        menuMapper.insert(menu);
    }

    @Override
    @Transactional
    @CacheEvict(value = "menus", allEntries = true)
    public void update(Menu menu) {
        menuMapper.updateById(menu);
    }

    @Override
    @Transactional
    @CacheEvict(value = "menus", allEntries = true)
    public void delete(Long id) {
        menuMapper.deleteById(id);
    }
}
