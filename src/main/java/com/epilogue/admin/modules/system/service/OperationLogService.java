package com.epilogue.admin.modules.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.epilogue.admin.modules.system.dto.OperationLogQuery;
import com.epilogue.admin.modules.system.model.OperationLog;

/**
 * 操作日志服务接口
 *
 * @author epilogue
 */
public interface OperationLogService {

    IPage<OperationLog> page(OperationLogQuery query);

    void save(OperationLog log);

    void delete(Long id);

    void cleanAll();
}
