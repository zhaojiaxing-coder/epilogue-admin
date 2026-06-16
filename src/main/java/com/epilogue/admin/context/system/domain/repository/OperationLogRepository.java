package com.epilogue.admin.context.system.domain.repository;

import com.epilogue.admin.context.system.domain.model.OperationLog;

import java.util.List;

/**
 * 操作日志仓储接口
 *
 * @author epilogue
 */
public interface OperationLogRepository {

    void save(OperationLog log);

    List<OperationLog> findAll();

    void deleteById(Long id);

    void deleteAll();
}
