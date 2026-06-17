package com.epilogue.admin.context.system.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 字典类型领域模型
 *
 * @author epilogue
 */
@Getter
@Setter
public class DictType implements Serializable {

    private Long id;
    private String dictName;
    private String dictType;
    private String status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public DictType() {}

    public static DictType create(String dictName, String dictType) {
        DictType dt = new DictType();
        dt.dictName = dictName;
        dt.dictType = dictType;
        dt.status = "0";
        dt.createTime = LocalDateTime.now();
        dt.updateTime = LocalDateTime.now();
        return dt;
    }

}
