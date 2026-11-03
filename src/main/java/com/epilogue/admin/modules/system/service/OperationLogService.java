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

    /**
     * 分页查询指定操作人自己的日志（个人中心使用，不暴露他人记录）。
     *
     * @param query        分页与业务类型过滤
     * @param operatorName 当前登录用户名
     * @return 分页结果
     */
    IPage<OperationLog> pageOwn(OperationLogQuery query, String operatorName);

    void save(OperationLog log);

    void delete(Long id);

    void cleanAll();
}
