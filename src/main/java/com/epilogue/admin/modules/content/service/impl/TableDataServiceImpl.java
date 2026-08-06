package com.epilogue.admin.modules.content.service.impl;

import com.epilogue.admin.modules.content.service.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.epilogue.admin.modules.content.mapper.TableDataMapper;
import com.epilogue.admin.modules.content.model.TableData;
import com.epilogue.admin.modules.content.service.TableDataService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 业务数据服务实现
 *
 * @author epilogue
 */
@Service
public class TableDataServiceImpl implements TableDataService {

    private final TableDataMapper tableDataMapper;

    public TableDataServiceImpl(TableDataMapper tableDataMapper) {
        this.tableDataMapper = tableDataMapper;
    }

    @Override
    public IPage<TableData> listPage(int page, int size, String keyword, String category, String status) {
        LambdaQueryWrapper<TableData> w = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            w.like(TableData::getName, keyword);
        }
        if (category != null && !category.isEmpty()) {
            w.eq(TableData::getCategory, category);
        }
        if (status != null && !status.isEmpty()) {
            w.eq(TableData::getStatus, status);
        }
        w.orderByDesc(TableData::getCreateTime);
        return tableDataMapper.selectPage(new Page<>(page, size), w);
    }

    @Override
    public TableData getById(Long id) {
        return tableDataMapper.selectById(id);
    }

    @Override
    @Transactional
    public void create(TableData data) {
        tableDataMapper.insert(data);
    }

    @Override
    @Transactional
    public void update(TableData data) {
        tableDataMapper.updateById(data);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        tableDataMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteBatch(java.util.List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        // 单条 SQL 批量逻辑删除 + 单一事务，整体成功或整体回滚
        tableDataMapper.deleteByIds(ids);
    }
}
