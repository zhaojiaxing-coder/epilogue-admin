package com.epilogue.admin.context.system.application.impl;

import com.epilogue.admin.context.system.application.MenuApplicationService;
import com.epilogue.admin.context.system.domain.model.Menu;
import com.epilogue.admin.context.system.domain.repository.MenuRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 菜单应用服务实现
 *
 * @author epilogue
 */
@Service
public class MenuApplicationServiceImpl implements MenuApplicationService {

    private static final Set<String> ADMIN_ONLY_PATHS = Set.of(
        "/operation-log", "/dict", "/config"
    );

    private final MenuRepository menuRepository;

    public MenuApplicationServiceImpl(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    @Override
    @Cacheable(value = "menus", key = "'routes'")
    public List<Menu> getRoutes() {
        return menuRepository.findActive();
    }

    @Override
    @Cacheable(value = "menus", key = "'routes:' + #role")
    public List<Menu> getRoutes(String role) {
        List<Menu> all = menuRepository.findActive();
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
        return menuRepository.findAll();
    }

    @Override
    @Transactional
    @CacheEvict(value = "menus", allEntries = true)
    public void create(Menu menu) {
        menuRepository.save(menu);
    }

    @Override
    @Transactional
    @CacheEvict(value = "menus", allEntries = true)
    public void update(Menu menu) {
        menuRepository.save(menu);
    }

    @Override
    @Transactional
    @CacheEvict(value = "menus", allEntries = true)
    public void delete(Long id) {
        menuRepository.deleteById(id);
    }
}
