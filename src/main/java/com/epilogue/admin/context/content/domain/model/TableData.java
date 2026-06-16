package com.epilogue.admin.context.content.domain.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 业务数据领域模型
 *
 * @author epilogue
 */
public class TableData implements Serializable {

    private Long id;
    private String name;
    private String category;
    private BigDecimal amount;
    private String status;
    private LocalDate date;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public TableData() {}

    public static TableData create(String name, String category, BigDecimal amount,
                                   String status, LocalDate date) {
        TableData data = new TableData();
        data.name = name;
        data.category = category;
        data.amount = amount;
        data.status = status;
        data.date = date;
        data.createTime = LocalDateTime.now();
        data.updateTime = LocalDateTime.now();
        return data;
    }

    public void update(String name, String category, BigDecimal amount,
                       String status, LocalDate date) {
        this.name = name;
        this.category = category;
        this.amount = amount;
        this.status = status;
        this.date = date;
        this.updateTime = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
