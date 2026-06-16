package com.epilogue.admin.context.system.domain.repository;

import com.epilogue.admin.context.system.domain.model.Config;

import java.util.List;
import java.util.Optional;

/**
 * 参数配置仓储接口
 *
 * @author epilogue
 */
public interface ConfigRepository {

    Optional<Config> findById(Long id);

    Optional<Config> findByKey(String configKey);

    List<Config> findAll();

    void save(Config config);

    void deleteById(Long id);
}
