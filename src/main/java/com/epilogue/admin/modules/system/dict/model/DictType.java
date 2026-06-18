package com.epilogue.admin.modules.system.dict.model;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 字典类型
 *
 * @author epilogue
 */
@Data
@TableName("sys_dict_type")
@Schema(description = "字典类型")
public class DictType implements Serializable {

    @Schema(description = "字典类型 ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "字典名称", example = "用户状态")
    @NotBlank(message = "字典名称不能为空")
    @Size(max = 100, message = "字典名称长度不能超过 100 个字符")
    private String dictName;

    @Schema(description = "字典类型编码", example = "sys_user_status")
    @NotBlank(message = "字典类型不能为空")
    @Size(max = 100, message = "字典类型长度不能超过 100 个字符")
    @Pattern(regexp = "^[A-Za-z0-9_:-]+$", message = "字典类型只能包含字母、数字、下划线、冒号和中划线")
    private String dictType;

    @Schema(description = "状态：0 正常，1 停用", example = "0")
    @Pattern(regexp = "^$|^[01]$", message = "状态只能为 0 或 1")
    private String status;

    @Schema(description = "备注")
    @Size(max = 500, message = "备注长度不能超过 500 个字符")
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    public static DictType create(String dictName, String dictType) {
        DictType dt = new DictType();
        dt.dictName = dictName;
        dt.dictType = dictType;
        dt.status = "0";
        dt.createTime = LocalDateTime.now();
        dt.updateTime = LocalDateTime.now();
        return dt;
    }

    // Explicit getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDictName() { return dictName; }
    public void setDictName(String dictName) { this.dictName = dictName; }

    public String getDictType() { return dictType; }
    public void setDictType(String dictType) { this.dictType = dictType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
