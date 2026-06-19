package com.epilogue.admin.common.foundation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 分页响应封装，前端表格组件期望格式: { total: N, rows: [...] }
 *
 * @author epilogue
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TableDataInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    // 总记录数
    private long total;

    // 当前页数据列表
    private List<?> rows;

    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }

    public List<?> getRows() { return rows; }
    public void setRows(List<?> rows) { this.rows = rows; }
}
