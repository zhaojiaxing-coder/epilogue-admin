package com.epilogue.admin.modules.system.service;

import com.epilogue.admin.common.foundation.CommonPageQuery;
import com.epilogue.admin.common.foundation.TableDataInfo;
import com.epilogue.admin.modules.system.model.Config;

import java.util.List;

/**
 * 参数配置服务接口
 *
 * @author epilogue
 */
public interface ConfigService {

    List<Config> listAll();

    /**
     * 分页查询参数配置，供后台表格使用（前端表格需要 {total, rows} 结构）。
     *
     * @param query 分页与关键词参数
     * @return 分页结果
     */
    TableDataInfo listPage(CommonPageQuery query);

    String getValueByKey(String configKey);

    void create(Config config);

    void update(Config config);

    void delete(Long id);
}
