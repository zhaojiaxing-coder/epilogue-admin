package com.epilogue.admin.modules.content.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.epilogue.admin.modules.content.dto.TableDataQuery;
import com.epilogue.admin.modules.content.model.TableData;

import java.util.List;

/**
 * 业务数据服务接口
 *
 * @author epilogue
 */
public interface TableDataService {

    IPage<TableData> listPage(TableDataQuery query);

    TableData getById(Long id);

    void create(TableData data);

    void update(TableData data);

    void delete(Long id);

    /** 批量删除：单条 SQL + 单一事务，保证原子性。 */
    void deleteBatch(List<Long> ids);
}
