package com.epilogue.admin.context.system.domain.model;

import com.epilogue.admin.shared.domain.AggregateRoot;
import com.epilogue.admin.shared.domain.Identifier;

import java.time.LocalDateTime;

/**
 * 字典类型聚合根
 *
 * @author epilogue
 */
public class DictType extends AggregateRoot<DictType.DictTypeId> {

    private DictTypeId id;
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

    @Override
    public DictTypeId getId() { return id; }
    public void setId(DictTypeId id) { this.id = id; }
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

    public static class DictTypeId extends Identifier {
        public DictTypeId(String value) { super(value); }
        public static DictTypeId of(Long id) { return new DictTypeId(String.valueOf(id)); }
        public Long toLong() { return Long.valueOf(getValue()); }
    }
}
