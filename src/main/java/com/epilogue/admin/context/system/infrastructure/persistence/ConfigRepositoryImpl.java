package com.epilogue.admin.context.system.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.epilogue.admin.context.system.domain.model.Config;
import com.epilogue.admin.context.system.domain.model.Config.ConfigId;
import com.epilogue.admin.context.system.domain.repository.ConfigRepository;
import com.epilogue.admin.context.system.infrastructure.persistence.mapper.ConfigPOMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class ConfigRepositoryImpl implements ConfigRepository {

    private final ConfigPOMapper mapper;

    public ConfigRepositoryImpl(ConfigPOMapper mapper) { this.mapper = mapper; }

    @Override
    public Optional<Config> findById(ConfigId id) {
        return Optional.ofNullable(mapper.selectById(id.toLong())).map(this::toDomain);
    }

    @Override
    public Optional<Config> findByKey(String configKey) {
        LambdaQueryWrapper<ConfigPO> w = new LambdaQueryWrapper<>();
        w.eq(ConfigPO::getConfigKey, configKey);
        return Optional.ofNullable(mapper.selectOne(w)).map(this::toDomain);
    }

    @Override
    public List<Config> findAll() {
        LambdaQueryWrapper<ConfigPO> w = new LambdaQueryWrapper<>();
        w.orderByDesc(ConfigPO::getCreateTime);
        return mapper.selectList(w).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public void save(Config config) {
        ConfigPO po = toPO(config);
        if (config.getId() != null && mapper.selectById(config.getId().toLong()) != null) {
            mapper.updateById(po);
        } else {
            mapper.insert(po);
        }
    }

    @Override
    public void deleteById(ConfigId id) { mapper.deleteById(id.toLong()); }

    private Config toDomain(ConfigPO po) {
        Config c = new Config();
        c.setId(ConfigId.of(po.getId()));
        c.setConfigName(po.getConfigName());
        c.setConfigKey(po.getConfigKey());
        c.setConfigValue(po.getConfigValue());
        c.setConfigType(po.getConfigType());
        c.setRemark(po.getRemark());
        c.setCreateTime(po.getCreateTime());
        c.setUpdateTime(po.getUpdateTime());
        return c;
    }

    private ConfigPO toPO(Config c) {
        ConfigPO po = new ConfigPO();
        if (c.getId() != null) po.setId(c.getId().toLong());
        po.setConfigName(c.getConfigName());
        po.setConfigKey(c.getConfigKey());
        po.setConfigValue(c.getConfigValue());
        po.setConfigType(c.getConfigType());
        po.setRemark(c.getRemark());
        po.setCreateTime(c.getCreateTime());
        po.setUpdateTime(c.getUpdateTime());
        return po;
    }
}
