package com.epilogue.admin.modules.system.service.impl;

import com.epilogue.admin.modules.system.service.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.epilogue.admin.modules.system.mapper.ConfigMapper;
import com.epilogue.admin.modules.system.model.Config;
import com.epilogue.admin.modules.system.service.ConfigService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 参数配置服务实现
 *
 * @author epilogue
 */
@Service
public class ConfigServiceImpl implements ConfigService {

    private final ConfigMapper configMapper;

    public ConfigServiceImpl(ConfigMapper configMapper) {
        this.configMapper = configMapper;
    }

    @Override
    @Cacheable(value = "configs", key = "'all'")
    public List<Config> listAll() {
        LambdaQueryWrapper<Config> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Config::getCreateTime);
        return configMapper.selectList(wrapper);
    }

    @Override
    @Cacheable(value = "configs", key = "#configKey")
    public String getValueByKey(String configKey) {
        LambdaQueryWrapper<Config> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Config::getConfigKey, configKey);
        return Optional.ofNullable(configMapper.selectOne(wrapper))
                .map(Config::getConfigValue)
                .orElse(null);
    }

    @Override
    @Transactional
    @CacheEvict(value = "configs", allEntries = true)
    public void create(Config config) {
        configMapper.insert(config);
    }

    @Override
    @Transactional
    @CacheEvict(value = "configs", allEntries = true)
    public void update(Config config) {
        configMapper.updateById(config);
    }

    @Override
    @Transactional
    @CacheEvict(value = "configs", allEntries = true)
    public void delete(Long id) {
        configMapper.deleteById(id);
    }
}
