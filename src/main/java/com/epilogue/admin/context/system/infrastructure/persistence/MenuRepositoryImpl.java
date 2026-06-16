package com.epilogue.admin.context.system.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.epilogue.admin.context.system.domain.model.Menu;
import com.epilogue.admin.context.system.domain.model.Menu.MenuId;
import com.epilogue.admin.context.system.domain.model.Menu.MenuStatus;
import com.epilogue.admin.context.system.domain.repository.MenuRepository;
import com.epilogue.admin.context.system.infrastructure.persistence.mapper.MenuPOMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class MenuRepositoryImpl implements MenuRepository {

    private final MenuPOMapper mapper;

    public MenuRepositoryImpl(MenuPOMapper mapper) { this.mapper = mapper; }

    @Override
    public Optional<Menu> findById(MenuId id) {
        return Optional.ofNullable(mapper.selectById(id.toLong())).map(this::toDomain);
    }

    @Override
    public List<Menu> findAll() {
        LambdaQueryWrapper<MenuPO> w = new LambdaQueryWrapper<>();
        w.orderByAsc(MenuPO::getSort).orderByAsc(MenuPO::getId);
        return mapper.selectList(w).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Menu> findActive() {
        LambdaQueryWrapper<MenuPO> w = new LambdaQueryWrapper<>();
        w.eq(MenuPO::getStatus, "0").orderByAsc(MenuPO::getSort).orderByAsc(MenuPO::getId);
        return mapper.selectList(w).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public void save(Menu menu) {
        MenuPO po = toPO(menu);
        if (menu.getId() != null && mapper.selectById(menu.getId().toLong()) != null) {
            mapper.updateById(po);
        } else {
            mapper.insert(po);
        }
    }

    @Override
    public void deleteById(MenuId id) { mapper.deleteById(id.toLong()); }

    private Menu toDomain(MenuPO po) {
        Menu m = new Menu();
        m.setId(MenuId.of(po.getId()));
        if (po.getParentId() != null) m.setParent(MenuId.of(po.getParentId()));
        m.setTitle(po.getTitle());
        m.setPath(po.getPath());
        m.setComponent(po.getComponent());
        m.setIcon(po.getIcon());
        m.setSort(po.getSort());
        m.setHidden(po.getHidden());
        m.setStatus(MenuStatus.fromCode(po.getStatus()));
        m.setCreateTime(po.getCreateTime());
        m.setUpdateTime(po.getUpdateTime());
        return m;
    }

    private MenuPO toPO(Menu m) {
        MenuPO po = new MenuPO();
        if (m.getId() != null) po.setId(m.getId().toLong());
        po.setParentId(m.getParentId() != null ? m.getParentId().toLong() : null);
        po.setTitle(m.getTitle());
        po.setPath(m.getPath());
        po.setComponent(m.getComponent());
        po.setIcon(m.getIcon());
        po.setSort(m.getSort());
        po.setHidden(m.getHidden());
        po.setStatus(m.getStatus() != null ? m.getStatus().getCode() : "0");
        po.setCreateTime(m.getCreateTime());
        po.setUpdateTime(m.getUpdateTime());
        return po;
    }
}
