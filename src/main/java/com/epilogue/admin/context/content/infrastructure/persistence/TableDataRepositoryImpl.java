package com.epilogue.admin.context.content.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.epilogue.admin.context.content.domain.model.TableData;
import com.epilogue.admin.context.content.domain.model.TableData.TableDataId;
import com.epilogue.admin.context.content.domain.repository.TableDataRepository;
import com.epilogue.admin.context.content.infrastructure.persistence.mapper.TableDataPOMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class TableDataRepositoryImpl implements TableDataRepository {

    private final TableDataPOMapper mapper;

    public TableDataRepositoryImpl(TableDataPOMapper mapper) { this.mapper = mapper; }

    @Override
    public Optional<TableData> findById(TableDataId id) {
        return Optional.ofNullable(mapper.selectById(id.toLong())).map(this::toDomain);
    }

    @Override
    public List<TableData> findAll() {
        LambdaQueryWrapper<TableDataPO> w = new LambdaQueryWrapper<>();
        w.orderByDesc(TableDataPO::getCreateTime);
        return mapper.selectList(w).stream().map(this::toDomain).collect(Collectors.toList());
    }

    public IPage<TableData> findPage(int page, int size, String keyword, String category, String status) {
        LambdaQueryWrapper<TableDataPO> w = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            w.like(TableDataPO::getName, keyword);
        }
        if (category != null && !category.isEmpty()) {
            w.eq(TableDataPO::getCategory, category);
        }
        if (status != null && !status.isEmpty()) {
            w.eq(TableDataPO::getStatus, status);
        }
        w.orderByDesc(TableDataPO::getCreateTime);
        IPage<TableDataPO> poPage = mapper.selectPage(new Page<>(page, size), w);
        return poPage.convert(this::toDomain);
    }

    @Override
    public void save(TableData data) {
        TableDataPO po = toPO(data);
        if (data.getId() != null && mapper.selectById(data.getId().toLong()) != null) {
            mapper.updateById(po);
        } else {
            mapper.insert(po);
        }
    }

    @Override
    public void deleteById(TableDataId id) { mapper.deleteById(id.toLong()); }

    private TableData toDomain(TableDataPO po) {
        TableData d = new TableData();
        d.setId(TableDataId.of(po.getId()));
        d.setName(po.getName());
        d.setCategory(po.getCategory());
        d.setAmount(po.getAmount());
        d.setStatus(po.getStatus());
        d.setDate(po.getDate());
        d.setCreateTime(po.getCreateTime());
        d.setUpdateTime(po.getUpdateTime());
        return d;
    }

    private TableDataPO toPO(TableData d) {
        TableDataPO po = new TableDataPO();
        if (d.getId() != null) po.setId(d.getId().toLong());
        po.setName(d.getName());
        po.setCategory(d.getCategory());
        po.setAmount(d.getAmount());
        po.setStatus(d.getStatus());
        po.setDate(d.getDate());
        po.setCreateTime(d.getCreateTime());
        po.setUpdateTime(d.getUpdateTime());
        return po;
    }
}
