package com.epilogue.admin.modules.content.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 表格数据列表查询参数
 * 前端发送: GET /api/table/list?page=1&size=10&keyword=xxx&category=xxx&status=xxx
 *
 * @author epilogue
 */
@Data
@Schema(description = "业务数据列表查询参数")
public class TableDataQuery {

    // 当前页码
    @Schema(description = "页码，从 1 开始", example = "1")
    @Min(value = 1, message = "页码必须大于等于 1")
    private Integer page = 1;

    // 每页条数
    @Schema(description = "每页条数，最大 100", example = "10")
    @Min(value = 1, message = "每页条数必须大于等于 1")
    @Max(value = 100, message = "每页条数不能超过 100")
    private Integer size = 10;

    // 关键词搜索（名称模糊匹配）
    @Schema(description = "关键词，最多 50 个字符", example = "订单")
    @Size(max = 50, message = "关键词长度不能超过 50 个字符")
    private String keyword;

    // 分类筛选
    @Schema(description = "分类，最多 50 个字符", example = "销售")
    @Size(max = 50, message = "分类长度不能超过 50 个字符")
    private String category;

    // 状态筛选
    @Schema(description = "状态，最多 20 个字符", example = "已完成")
    @Size(max = 20, message = "状态长度不能超过 20 个字符")
    private String status;

    // Explicit getters/setters
    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }

    public Integer getSize() { return size; }
    public void setSize(Integer size) { this.size = size; }

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
