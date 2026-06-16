package com.epilogue.admin.context.system.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.epilogue.admin.context.system.domain.model.DictType;
import com.epilogue.admin.context.system.domain.repository.DictTypeRepository;
import com.epilogue.admin.context.system.infrastructure.persistence.mapper.DictTypePOMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class DictTypeRepositoryImpl implements DictTypeRepository {

    private final DictTypePOMapper mapper;

    public DictTypeRepositoryImpl(DictTypePOMapper mapper) { this.mapper = mapper; }

    @Override
    public Optional<DictType> findById(Long id) {
        return Optional.ofNullable(mapper.selectById(id)).map(this::toDomain);
    }

    @Override
    public List<DictType> findAll() {
        LambdaQueryWrapper<DictTypePO> w = new LambdaQueryWrapper<>();
        w.orderByDesc(DictTypePO::getCreateTime);
        return mapper.selectList(w).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public void save(DictType dictType) {
        DictTypePO po = toPO(dictType);
        if (dictType.getId() != null && mapper.selectById(dictType.getId()) != null) {
            mapper.updateById(po);
        } else {
            mapper.insert(po);
        }
    }

    @Override
    public void deleteById(Long id) { mapper.deleteById(id); }

    private DictType toDomain(DictTypePO po) {
        DictType dt = new DictType();
        dt.setId(po.getId());
        dt.setDictName(po.getDictName());
        dt.setDictType(po.getDictType());
        dt.setStatus(po.getStatus());
        dt.setRemark(po.getRemark());
        dt.setCreateTime(po.getCreateTime());
        dt.setUpdateTime(po.getUpdateTime());
        return dt;
    }

    private DictTypePO toPO(DictType dt) {
        DictTypePO po = new DictTypePO();
        if (dt.getId() != null) po.setId(dt.getId());
        po.setDictName(dt.getDictName());
        po.setDictType(dt.getDictType());
        po.setStatus(dt.getStatus());
        po.setRemark(dt.getRemark());
        po.setCreateTime(dt.getCreateTime());
        po.setUpdateTime(dt.getUpdateTime());
        return po;
    }
}
