package com.epilogue.admin.context.system.application;

import com.epilogue.admin.context.system.domain.model.Config;
import com.epilogue.admin.context.system.domain.model.Config.ConfigId;
import com.epilogue.admin.context.system.domain.repository.ConfigRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 参数配置应用服务
 *
 * @author epilogue
 */
@Service
public class ConfigApplicationService {

    private final ConfigRepository configRepository;

    public ConfigApplicationService(ConfigRepository configRepository) {
        this.configRepository = configRepository;
    }

    @Cacheable(value = "configs", key = "'all'")
    public List<Config> listAll() {
        return configRepository.findAll();
    }

    @Cacheable(value = "configs", key = "#configKey")
    public String getValueByKey(String configKey) {
        return configRepository.findByKey(configKey)
                .map(Config::getConfigValue)
                .orElse(null);
    }

    @Transactional
    @CacheEvict(value = "configs", allEntries = true)
    public void create(Config config) {
        configRepository.save(config);
    }

    @Transactional
    @CacheEvict(value = "configs", allEntries = true)
    public void update(Config config) {
        configRepository.save(config);
    }

    @Transactional
    @CacheEvict(value = "configs", allEntries = true)
    public void delete(Long id) {
        configRepository.deleteById(ConfigId.of(id));
    }
}
