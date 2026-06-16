package com.epilogue.admin.context.system.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.epilogue.admin.context.system.domain.model.OperationLog;
import com.epilogue.admin.context.system.domain.repository.OperationLogRepository;
import com.epilogue.admin.context.system.infrastructure.persistence.mapper.OperationLogPOMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class OperationLogRepositoryImpl implements OperationLogRepository {

    private final OperationLogPOMapper mapper;

    public OperationLogRepositoryImpl(OperationLogPOMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void save(OperationLog log) {
        mapper.insert(toPO(log));
    }

    @Override
    public List<OperationLog> findAll() {
        LambdaQueryWrapper<OperationLogPO> w = new LambdaQueryWrapper<>();
        w.orderByDesc(OperationLogPO::getCreateTime);
        return mapper.selectList(w).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        mapper.deleteById(id);
    }

    @Override
    public void deleteAll() {
        mapper.delete(new LambdaQueryWrapper<>());
    }

    private OperationLog toDomain(OperationLogPO po) {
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
    }

    private OperationLogPO toPO(OperationLog log) {
        OperationLogPO po = new OperationLogPO();
        po.setId(log.getId());
        po.setTitle(log.getTitle());
        po.setBusinessType(log.getBusinessType());
        po.setMethod(log.getMethod());
        po.setRequestMethod(log.getRequestMethod());
        po.setRequestUri(log.getRequestUri());
        po.setOperatorName(log.getOperatorName());
        po.setOperatorIp(log.getOperatorIp());
        po.setParams(log.getParams());
        po.setResult(log.getResult());
        po.setStatus(log.getStatus());
        po.setErrorMsg(log.getErrorMsg());
        po.setCostTime(log.getCostTime());
        po.setCreateTime(log.getCreateTime());
        return po;
    }
}
