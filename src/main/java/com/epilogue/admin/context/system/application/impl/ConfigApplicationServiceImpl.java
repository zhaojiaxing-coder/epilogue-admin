package com.epilogue.admin.context.system.application.impl;

import com.epilogue.admin.context.system.application.ConfigApplicationService;
import com.epilogue.admin.context.system.domain.model.Config;
import com.epilogue.admin.context.system.domain.repository.ConfigRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 参数配置应用服务实现
 *
 * @author epilogue
 */
@Service
public class ConfigApplicationServiceImpl implements ConfigApplicationService {

    private final ConfigRepository configRepository;

    public ConfigApplicationServiceImpl(ConfigRepository configRepository) {
        this.configRepository = configRepository;
    }

    @Override
    @Cacheable(value = "configs", key = "'all'")
    public List<Config> listAll() {
        return configRepository.findAll();
    }

    @Override
    @Cacheable(value = "configs", key = "#configKey")
    public String getValueByKey(String configKey) {
        return configRepository.findByKey(configKey)
                .map(Config::getConfigValue)
                .orElse(null);
    }

    @Override
    @Transactional
    @CacheEvict(value = "configs", allEntries = true)
    public void create(Config config) {
        configRepository.save(config);
    }

    @Override
    @Transactional
    @CacheEvict(value = "configs", allEntries = true)
    public void update(Config config) {
        configRepository.save(config);
    }

    @Override
    @Transactional
    @CacheEvict(value = "configs", allEntries = true)
    public void delete(Long id) {
        configRepository.deleteById(id);
    }
}
