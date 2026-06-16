package com.epilogue.admin.context.system.application;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.epilogue.admin.context.system.domain.model.OperationLog;
import com.epilogue.admin.context.system.interfaces.dto.OperationLogQuery;

/**
 * 操作日志应用服务接口
 *
 * @author epilogue
 */
public interface OperationLogApplicationService {

    IPage<OperationLog> page(OperationLogQuery query);

    void delete(Long id);

    void cleanAll();
}
