package com.epilogue.admin.context.content.application.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.epilogue.admin.context.content.application.TableDataApplicationService;
import com.epilogue.admin.context.content.domain.model.TableData;
import com.epilogue.admin.context.content.domain.repository.TableDataRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 业务数据应用服务实现
 *
 * @author epilogue
 */
@Service
public class TableDataApplicationServiceImpl implements TableDataApplicationService {

    private final TableDataRepository tableDataRepository;

    public TableDataApplicationServiceImpl(TableDataRepository tableDataRepository) {
        this.tableDataRepository = tableDataRepository;
    }

    @Override
    public IPage<TableData> listPage(int page, int size, String keyword, String category, String status) {
        return ((com.epilogue.admin.context.content.infrastructure.persistence.TableDataRepositoryImpl) tableDataRepository)
                .findPage(page, size, keyword, category, status);
    }

    @Override
    public TableData getById(Long id) {
        return tableDataRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public void create(TableData data) {
        tableDataRepository.save(data);
    }

    @Override
    @Transactional
    public void update(TableData data) {
        tableDataRepository.save(data);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        tableDataRepository.deleteById(id);
    }
}
