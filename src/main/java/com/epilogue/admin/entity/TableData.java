package com.epilogue.admin.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 业务数据实体，映射 table_data 表，用于 CRUD 演示
 *
 * @author epilogue
 */
@Data
@TableName("table_data")
public class TableData {

    /** 主键 ID，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 名称 */
    private String name;

    /** 分类 */
    private String category;

    /** 金额 */
    private BigDecimal amount;

    /** 状态 */
    private String status;

    /** 日期 */
    private LocalDate date;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 删除标记：0=正常，2=已删除（逻辑删除） */
    @TableLogic(value = "0", delval = "2")
    private String delFlag;
}
