package com.epilogue.admin.modules.system.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.epilogue.admin.common.foundation.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 字典类型
 *
 * @author epilogue
 */
@Data
@TableName("sys_dict_type")
@Schema(description = "字典类型")
public class DictType extends BaseEntity {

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

    public static DictType create(String dictName, String dictType) {
        DictType dt = new DictType();
        dt.dictName = dictName;
        dt.dictType = dictType;
        dt.status = "0";
        return dt;
    }

}
