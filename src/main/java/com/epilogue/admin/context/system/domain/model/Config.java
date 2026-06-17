package com.epilogue.admin.context.system.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 参数配置领域模型
 *
 * @author epilogue
 */
@Getter
@Setter
public class Config implements Serializable {

    private Long id;
    private String configName;
    private String configKey;
    private String configValue;
    private String configType;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public Config() {}

    public static Config create(String configName, String configKey, String configValue, String configType) {
        Config config = new Config();
        config.configName = configName;
        config.configKey = configKey;
        config.configValue = configValue;
        config.configType = configType;
        config.createTime = LocalDateTime.now();
        config.updateTime = LocalDateTime.now();
        return config;
    }

    public void updateValue(String newValue) {
        this.configValue = newValue;
        this.updateTime = LocalDateTime.now();
    }

}
