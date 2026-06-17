package com.epilogue.admin.context.system.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 字典数据领域模型
 *
 * @author epilogue
 */
@Getter
@Setter
public class DictData implements Serializable {

    private Long id;
    private String dictType;
    private String label;
    private String value;
    private Integer sort;
    private String status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public DictData() {}

    public static DictData create(String dictType, String label, String value, Integer sort) {
        DictData dd = new DictData();
        dd.dictType = dictType;
        dd.label = label;
        dd.value = value;
        dd.sort = sort != null ? sort : 0;
        dd.status = "0";
        dd.createTime = LocalDateTime.now();
        dd.updateTime = LocalDateTime.now();
        return dd;
    }

}
