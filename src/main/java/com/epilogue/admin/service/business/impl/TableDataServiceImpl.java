package com.epilogue.admin.service.business.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.epilogue.admin.entity.TableData;
import com.epilogue.admin.mapper.TableDataMapper;
import com.epilogue.admin.service.business.ITableDataService;
import org.springframework.stereotype.Service;

/**
 * 业务数据服务实现
 *
 * @author epilogue
 */
@Service
public class TableDataServiceImpl extends ServiceImpl<TableDataMapper, TableData> implements ITableDataService {
    // 所有 CRUD 方法继承自 ServiceImpl，自定义业务逻辑可在此扩展
}
