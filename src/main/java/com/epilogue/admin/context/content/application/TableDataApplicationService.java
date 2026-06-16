package com.epilogue.admin.context.content.application;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.epilogue.admin.context.content.domain.model.TableData;

/**
 * 业务数据应用服务接口
 *
 * @author epilogue
 */
public interface TableDataApplicationService {

    IPage<TableData> listPage(int page, int size, String keyword, String category, String status);

    TableData getById(Long id);

    void create(TableData data);

    void update(TableData data);

    void delete(Long id);
}
