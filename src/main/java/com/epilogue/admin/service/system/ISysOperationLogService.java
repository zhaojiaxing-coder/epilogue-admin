package com.epilogue.admin.service.system;

import com.baomidou.mybatisplus.extension.service.IService;
import com.epilogue.admin.entity.SysOperationLog;

/**
 * 操作日志服务接口
 *
 * @author epilogue
 */
public interface ISysOperationLogService extends IService<SysOperationLog> {

    /**
     * 清空所有操作日志
     */
    void cleanAll();
}
