package com.epilogue.admin.context.system.domain.model;

import com.epilogue.admin.shared.domain.AggregateRoot;
import com.epilogue.admin.shared.domain.Identifier;

import java.time.LocalDateTime;

/**
 * 参数配置聚合根
 *
 * @author epilogue
 */
public class Config extends AggregateRoot<Config.ConfigId> {

    private ConfigId id;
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

    @Override
    public ConfigId getId() { return id; }
    public void setId(ConfigId id) { this.id = id; }
    public String getConfigName() { return configName; }
    public void setConfigName(String configName) { this.configName = configName; }
    public String getConfigKey() { return configKey; }
    public void setConfigKey(String configKey) { this.configKey = configKey; }
    public String getConfigValue() { return configValue; }
    public void setConfigValue(String configValue) { this.configValue = configValue; }
    public String getConfigType() { return configType; }
    public void setConfigType(String configType) { this.configType = configType; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    public static class ConfigId extends Identifier {
        public ConfigId(String value) { super(value); }
        public static ConfigId of(Long id) { return new ConfigId(String.valueOf(id)); }
        public Long toLong() { return Long.valueOf(getValue()); }
    }
}
