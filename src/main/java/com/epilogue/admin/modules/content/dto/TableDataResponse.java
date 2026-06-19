package com.epilogue.admin.modules.content.dto;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 表格数据响应，匹配前端表格列定义。
 *
 * @author epilogue
 */
@Data
@Builder
public class TableDataResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    // 主键 ID
    private Long id;

    // 名称
    private String name;

    // 分类
    private String category;

    // 金额（格式化字符串，如 "¥12,500"）
    private String amount;

    // 状态文本
    private String status;

    // 状态标签类型：success / warning / ""
    private String statusType;

    // 日期
    private String date;
}
