package com.epilogue.admin.context.system.domain.model;

import com.epilogue.admin.shared.domain.AggregateRoot;
import com.epilogue.admin.shared.domain.Identifier;

import java.time.LocalDateTime;

/**
 * 字典数据聚合根
 *
 * @author epilogue
 */
public class DictData extends AggregateRoot<DictData.DictDataId> {

    private DictDataId id;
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

    @Override
    public DictDataId getId() { return id; }
    public void setId(DictDataId id) { this.id = id; }
    public String getDictType() { return dictType; }
    public void setDictType(String dictType) { this.dictType = dictType; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
    public Integer getSort() { return sort; }
    public void setSort(Integer sort) { this.sort = sort; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    public static class DictDataId extends Identifier {
        public DictDataId(String value) { super(value); }
        public static DictDataId of(Long id) { return new DictDataId(String.valueOf(id)); }
        public Long toLong() { return Long.valueOf(getValue()); }
    }
}
