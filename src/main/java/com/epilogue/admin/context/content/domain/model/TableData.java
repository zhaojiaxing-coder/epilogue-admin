package com.epilogue.admin.context.content.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 业务数据领域模型
 *
 * @author epilogue
 */
@Getter
@Setter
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

}
