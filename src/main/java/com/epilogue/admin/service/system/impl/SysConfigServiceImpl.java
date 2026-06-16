package com.epilogue.admin.service.system.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.epilogue.admin.entity.SysConfig;
import com.epilogue.admin.mapper.SysConfigMapper;
import com.epilogue.admin.service.system.ISysConfigService;
import org.springframework.stereotype.Service;

/**
 * 参数配置服务实现
 *
 * @author epilogue
 */
@Service
public class SysConfigServiceImpl extends ServiceImpl<SysConfigMapper, SysConfig> implements ISysConfigService {

    @Override
    public String getConfigValueByKey(String configKey) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysConfig::getConfigKey, configKey);
        SysConfig config = this.getOne(wrapper);
        return config == null ? null : config.getConfigValue();
    }
}
