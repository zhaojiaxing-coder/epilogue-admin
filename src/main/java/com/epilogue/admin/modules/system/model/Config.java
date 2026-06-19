package com.epilogue.admin.modules.system.model;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 参数配置模型，映射 sys_config 表。
 *
 * @author epilogue
 */
@Getter
@Setter
@Schema(description = "系统参数配置")
@TableName("sys_config")
public class Config implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "配置 ID")
    private Long id;

    @Schema(description = "配置名称", example = "系统名称")
    @NotBlank(message = "配置名称不能为空")
    @Size(max = 100, message = "配置名称长度不能超过 100 个字符")
    private String configName;

    @Schema(description = "配置键名", example = "system.name")
    @NotBlank(message = "配置键名不能为空")
    @Size(max = 100, message = "配置键名长度不能超过 100 个字符")
    @Pattern(regexp = "^[A-Za-z0-9_.:-]+$", message = "配置键名只能包含字母、数字、下划线、点、冒号和中划线")
    private String configKey;

    @Schema(description = "配置键值")
    @NotBlank(message = "配置键值不能为空")
    @Size(max = 1000, message = "配置键值长度不能超过 1000 个字符")
    private String configValue;

    @Schema(description = "配置类型", example = "Y")
    @Pattern(regexp = "^$|^[YN]$", message = "配置类型只能为 Y 或 N")
    private String configType;

    @Schema(description = "备注")
    @Size(max = 500, message = "备注长度不能超过 500 个字符")
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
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
