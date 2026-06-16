package com.epilogue.admin.context.system.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.epilogue.admin.context.system.domain.model.DictData;
import com.epilogue.admin.context.system.domain.repository.DictDataRepository;
import com.epilogue.admin.context.system.infrastructure.persistence.mapper.DictDataPOMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class DictDataRepositoryImpl implements DictDataRepository {

    private final DictDataPOMapper mapper;

    public DictDataRepositoryImpl(DictDataPOMapper mapper) { this.mapper = mapper; }

    @Override
    public Optional<DictData> findById(Long id) {
        return Optional.ofNullable(mapper.selectById(id)).map(this::toDomain);
    }

    @Override
    public List<DictData> findByDictType(String dictType) {
        LambdaQueryWrapper<DictDataPO> w = new LambdaQueryWrapper<>();
        w.eq(DictDataPO::getDictType, dictType).eq(DictDataPO::getStatus, "0").orderByAsc(DictDataPO::getSort);
        return mapper.selectList(w).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<DictData> findAll() {
        LambdaQueryWrapper<DictDataPO> w = new LambdaQueryWrapper<>();
        w.orderByAsc(DictDataPO::getSort).orderByDesc(DictDataPO::getCreateTime);
        return mapper.selectList(w).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public void save(DictData dictData) {
        DictDataPO po = toPO(dictData);
        if (dictData.getId() != null && mapper.selectById(dictData.getId()) != null) {
            mapper.updateById(po);
        } else {
            mapper.insert(po);
        }
    }

    @Override
    public void deleteById(Long id) { mapper.deleteById(id); }

    private DictData toDomain(DictDataPO po) {
        DictData dd = new DictData();
        dd.setId(po.getId());
        dd.setDictType(po.getDictType());
        dd.setLabel(po.getLabel());
        dd.setValue(po.getValue());
        dd.setSort(po.getSort());
        dd.setStatus(po.getStatus());
        dd.setRemark(po.getRemark());
        dd.setCreateTime(po.getCreateTime());
        dd.setUpdateTime(po.getUpdateTime());
        return dd;
    }

    private DictDataPO toPO(DictData dd) {
        DictDataPO po = new DictDataPO();
        if (dd.getId() != null) po.setId(dd.getId());
        po.setDictType(dd.getDictType());
        po.setLabel(dd.getLabel());
        po.setValue(dd.getValue());
        po.setSort(dd.getSort());
        po.setStatus(dd.getStatus());
        po.setRemark(dd.getRemark());
        po.setCreateTime(dd.getCreateTime());
        po.setUpdateTime(dd.getUpdateTime());
        return po;
    }
}
