package com.epilogue.admin.dto;

import lombok.Data;

/**
 * 表格数据列表查询参数
 * 前端发送: GET /api/table/list?page=1&size=10&keyword=xxx&category=xxx&status=xxx
 *
 * @author epilogue
 */
@Data
public class TableDataQuery {

    /** 当前页码 */
    private Integer page = 1;

    /** 每页条数 */
    private Integer size = 10;

    /** 关键词搜索（名称模糊匹配） */
    private String keyword;

    /** 分类筛选 */
    private String category;

    /** 状态筛选 */
    private String status;
}
