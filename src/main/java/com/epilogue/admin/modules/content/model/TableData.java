package com.epilogue.admin.modules.content.model;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 业务数据模型，映射 table_data 表。
 *
 * @author epilogue
 */
@Data
@TableName("table_data")
@Schema(description = "业务数据")
public class TableData implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键 ID", example = "1")
    private Long id;

    @Schema(description = "名称", example = "示例数据")
    @NotBlank(message = "名称不能为空")
    @Size(max = 100, message = "名称长度不能超过 100 个字符")
    private String name;

    @Schema(description = "分类", example = "销售")
    @NotBlank(message = "分类不能为空")
    @Size(max = 50, message = "分类长度不能超过 50 个字符")
    private String category;

    @Schema(description = "金额", example = "100.00")
    @NotNull(message = "金额不能为空")
    @DecimalMin(value = "0.00", message = "金额不能小于 0")
    private BigDecimal amount;

    @Schema(description = "状态", example = "已完成")
    @NotBlank(message = "状态不能为空")
    @Size(max = 20, message = "状态长度不能超过 20 个字符")
    private String status;

    @Schema(description = "日期", example = "2026-06-18")
    @NotNull(message = "日期不能为空")
    private LocalDate date;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic(value = "0", delval = "2")
    private String delFlag;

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
