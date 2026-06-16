package com.epilogue.admin.service.system.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.epilogue.admin.entity.SysOperationLog;
import com.epilogue.admin.mapper.SysOperationLogMapper;
import com.epilogue.admin.service.system.ISysOperationLogService;
import org.springframework.stereotype.Service;

/**
 * 操作日志服务实现
 *
 * @author epilogue
 */
@Service
public class SysOperationLogServiceImpl extends ServiceImpl<SysOperationLogMapper, SysOperationLog> implements ISysOperationLogService {

    @Override
    public void cleanAll() {
        this.remove(new LambdaQueryWrapper<>());
    }
}
