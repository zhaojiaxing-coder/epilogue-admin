package com.epilogue.admin.common.core.domain;

import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 控制器基类，提供通用分页包装等辅助方法
 *
 * @author epilogue
 */
public class BaseController {

    /**
     * 将 MyBatis-Plus 分页结果包装为前端兼容的 TableDataInfo
     *
     * @param page MyBatis-Plus 分页对象
     * @return 分页响应
     */
    protected TableDataInfo getDataTable(IPage<?> page) {
        return new TableDataInfo(page.getTotal(), page.getRecords());
    }
}
