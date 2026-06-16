package com.epilogue.admin.context.system.domain.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 字典类型领域模型
 *
 * @author epilogue
 */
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
