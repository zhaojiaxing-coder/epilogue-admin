package com.epilogue.admin.service.system;

import com.baomidou.mybatisplus.extension.service.IService;
import com.epilogue.admin.entity.SysConfig;

/**
 * 参数配置服务接口
 *
 * @author epilogue
 */
public interface ISysConfigService extends IService<SysConfig> {

    /**
     * 根据键名查询参数值
     */
    String getConfigValueByKey(String configKey);
}
