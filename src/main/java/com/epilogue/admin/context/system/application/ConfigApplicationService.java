package com.epilogue.admin.context.system.application;

import com.epilogue.admin.context.system.domain.model.Config;

import java.util.List;

/**
 * 参数配置应用服务接口
 *
 * @author epilogue
 */
public interface ConfigApplicationService {

    List<Config> listAll();

    String getValueByKey(String configKey);

    void create(Config config);

    void update(Config config);

    void delete(Long id);
}
