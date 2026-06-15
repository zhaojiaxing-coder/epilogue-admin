package com.epilogue.admin.service.business.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.epilogue.admin.entity.TableData;
import com.epilogue.admin.mapper.TableDataMapper;
import com.epilogue.admin.service.business.ITableDataService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 业务数据服务实现
 *
 * @author epilogue
 */
@Service
public class TableDataServiceImpl extends ServiceImpl<TableDataMapper, TableData> implements ITableDataService {
    // 所有 CRUD 方法继承自 ServiceImpl，自定义业务逻辑可在此扩展

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean save(TableData entity) {
        return super.save(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateById(TableData entity) {
        return super.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeById(java.io.Serializable id) {
        return super.removeById(id);
    }
}
