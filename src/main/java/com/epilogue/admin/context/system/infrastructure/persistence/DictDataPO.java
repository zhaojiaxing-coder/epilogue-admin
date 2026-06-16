package com.epilogue.admin.context.system.infrastructure.persistence;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_dict_data")
public class DictDataPO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String dictType;
    private String label;
    private String value;
    private Integer sort;
    private String status;
    private String remark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
