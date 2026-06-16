package com.epilogue.admin.context.system.domain.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 参数配置领域模型
 *
 * @author epilogue
 */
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

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
}
