package com.epilogue.admin.modules.content.dto;

/**
 * 表格数据响应 VO，匹配前端表格列定义
 *
 * @author epilogue
 */
public class TableDataVo {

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

    // Explicit builder
    public static TableDataVoBuilder builder() {
        return new TableDataVoBuilder();
    }

    public static class TableDataVoBuilder {
        private Long id;
        private String name;
        private String category;
        private String amount;
        private String status;
        private String statusType;
        private String date;

        public TableDataVoBuilder id(Long id) { this.id = id; return this; }
        public TableDataVoBuilder name(String name) { this.name = name; return this; }
        public TableDataVoBuilder category(String category) { this.category = category; return this; }
        public TableDataVoBuilder amount(String amount) { this.amount = amount; return this; }
        public TableDataVoBuilder status(String status) { this.status = status; return this; }
        public TableDataVoBuilder statusType(String statusType) { this.statusType = statusType; return this; }
        public TableDataVoBuilder date(String date) { this.date = date; return this; }

        public TableDataVo build() {
            TableDataVo vo = new TableDataVo();
            vo.id = this.id;
            vo.name = this.name;
            vo.category = this.category;
            vo.amount = this.amount;
            vo.status = this.status;
            vo.statusType = this.statusType;
            vo.date = this.date;
            return vo;
        }
    }

    // Explicit getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getAmount() { return amount; }
    public void setAmount(String amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getStatusType() { return statusType; }
    public void setStatusType(String statusType) { this.statusType = statusType; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}
