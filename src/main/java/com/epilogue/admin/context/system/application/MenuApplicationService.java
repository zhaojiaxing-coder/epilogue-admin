package com.epilogue.admin.context.system.application;

import com.epilogue.admin.context.system.domain.model.Menu;
import com.epilogue.admin.context.system.domain.model.Menu.MenuId;
import com.epilogue.admin.context.system.domain.repository.MenuRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 菜单应用服务
 *
 * @author epilogue
 */
@Service
public class MenuApplicationService {

    private final MenuRepository menuRepository;

    public MenuApplicationService(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    public List<Menu> getRoutes() {
        return menuRepository.findActive();
    }

    public List<Menu> listAll() {
        return menuRepository.findAll();
    }

    @Transactional
    public void create(Menu menu) {
        menuRepository.save(menu);
    }

    @Transactional
    public void update(Menu menu) {
        menuRepository.save(menu);
    }

    @Transactional
    public void delete(Long id) {
        menuRepository.deleteById(MenuId.of(id));
    }
}
