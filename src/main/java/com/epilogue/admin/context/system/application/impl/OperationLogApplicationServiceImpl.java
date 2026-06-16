package com.epilogue.admin.context.system.application.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.epilogue.admin.context.system.application.OperationLogApplicationService;
import com.epilogue.admin.context.system.domain.model.OperationLog;
import com.epilogue.admin.context.system.domain.repository.OperationLogRepository;
import com.epilogue.admin.context.system.infrastructure.persistence.OperationLogPO;
import com.epilogue.admin.context.system.infrastructure.persistence.mapper.OperationLogPOMapper;
import com.epilogue.admin.context.system.interfaces.dto.OperationLogQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

/**
 * 操作日志应用服务实现
 *
 * @author epilogue
 */
@Service
public class OperationLogApplicationServiceImpl implements OperationLogApplicationService {

    private final OperationLogRepository operationLogRepository;
    private final OperationLogPOMapper operationLogPOMapper;

    public OperationLogApplicationServiceImpl(OperationLogRepository operationLogRepository,
                                               OperationLogPOMapper operationLogPOMapper) {
        this.operationLogRepository = operationLogRepository;
        this.operationLogPOMapper = operationLogPOMapper;
    }

    @Override
    public IPage<OperationLog> page(OperationLogQuery query) {
        LambdaQueryWrapper<OperationLogPO> wrapper = new LambdaQueryWrapper<>();
        if (query.getKeyword() != null && !query.getKeyword().isBlank()) {
            wrapper.and(w -> w.like(OperationLogPO::getTitle, query.getKeyword())
                    .or().like(OperationLogPO::getRequestUri, query.getKeyword())
                    .or().like(OperationLogPO::getOperatorName, query.getKeyword()));
        }
        if (query.getBusinessType() != null && !query.getBusinessType().isBlank()) {
            wrapper.eq(OperationLogPO::getBusinessType, query.getBusinessType());
        }
        if (query.getOperatorName() != null && !query.getOperatorName().isBlank()) {
            wrapper.like(OperationLogPO::getOperatorName, query.getOperatorName());
        }
        if (query.getStatus() != null && !query.getStatus().isBlank()) {
            wrapper.eq(OperationLogPO::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(OperationLogPO::getCreateTime);

        Page<OperationLogPO> page = new Page<>(query.getPage(), query.getSize());
        IPage<OperationLogPO> poPage = operationLogPOMapper.selectPage(page, wrapper);

        IPage<OperationLog> result = new Page<>(poPage.getCurrent(), poPage.getSize(), poPage.getTotal());
        result.setRecords(poPage.getRecords().stream().map(po -> {
            OperationLog log = new OperationLog();
            log.setId(po.getId());
            log.setTitle(po.getTitle());
            log.setBusinessType(po.getBusinessType());
            log.setMethod(po.getMethod());
            log.setRequestMethod(po.getRequestMethod());
            log.setRequestUri(po.getRequestUri());
            log.setOperatorName(po.getOperatorName());
            log.setOperatorIp(po.getOperatorIp());
            log.setParams(po.getParams());
            log.setResult(po.getResult());
            log.setStatus(po.getStatus());
            log.setErrorMsg(po.getErrorMsg());
            log.setCostTime(po.getCostTime());
            log.setCreateTime(po.getCreateTime());
            return log;
        }).collect(Collectors.toList()));
        return result;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        operationLogRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void cleanAll() {
        operationLogRepository.deleteAll();
    }
}
