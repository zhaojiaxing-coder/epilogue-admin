package com.epilogue.admin.modules.system.service.impl;

import com.epilogue.admin.modules.system.service.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.epilogue.admin.modules.system.dto.OperationLogQuery;
import com.epilogue.admin.modules.system.mapper.OperationLogMapper;
import com.epilogue.admin.modules.system.model.OperationLog;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 操作日志服务实现
 *
 * @author epilogue
 */
@Service
public class OperationLogServiceImpl implements OperationLogService {

    private final OperationLogMapper operationLogMapper;

    public OperationLogServiceImpl(OperationLogMapper operationLogMapper) {
        this.operationLogMapper = operationLogMapper;
    }

    @Override
    public IPage<OperationLog> page(OperationLogQuery query) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (query.getKeyword() != null && !query.getKeyword().isBlank()) {
            wrapper.and(w -> w.like(OperationLog::getTitle, query.getKeyword())
                    .or().like(OperationLog::getRequestUri, query.getKeyword())
                    .or().like(OperationLog::getOperatorName, query.getKeyword()));
        }
        if (query.getBusinessType() != null && !query.getBusinessType().isBlank()) {
            wrapper.eq(OperationLog::getBusinessType, query.getBusinessType());
        }
        if (query.getOperatorName() != null && !query.getOperatorName().isBlank()) {
            wrapper.like(OperationLog::getOperatorName, query.getOperatorName());
        }
        if (query.getStatus() != null && !query.getStatus().isBlank()) {
            wrapper.eq(OperationLog::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(OperationLog::getCreateTime);

        Page<OperationLog> page = new Page<>(query.getPage(), query.getSize());
        return operationLogMapper.selectPage(page, wrapper);
    }

    @Override
    public IPage<OperationLog> pageOwn(OperationLogQuery query, String operatorName) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        // 操作人由登录态决定，忽略前端可能传入的 operatorName，避免越权查看他人日志。
        wrapper.eq(OperationLog::getOperatorName, operatorName);
        if (query.getBusinessType() != null && !query.getBusinessType().isBlank()) {
            wrapper.eq(OperationLog::getBusinessType, query.getBusinessType());
        }
        wrapper.orderByDesc(OperationLog::getCreateTime).orderByDesc(OperationLog::getId);

        Page<OperationLog> page = new Page<>(query.getPage(), query.getSize());
        return operationLogMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional
    public void save(OperationLog log) {
        operationLogMapper.insert(log);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        operationLogMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void cleanAll() {
        operationLogMapper.delete(new LambdaQueryWrapper<>());
    }
}
