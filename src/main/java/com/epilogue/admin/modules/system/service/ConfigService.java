package com.epilogue.admin.modules.system.service;

import com.epilogue.admin.modules.system.model.Config;

import java.util.List;

/**
 * 参数配置服务接口
 *
 * @author epilogue
 */
public interface ConfigService {

    List<Config> listAll();

    String getValueByKey(String configKey);

    void create(Config config);

    void update(Config config);

    void delete(Long id);
}
