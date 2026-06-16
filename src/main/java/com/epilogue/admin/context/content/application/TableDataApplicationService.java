package com.epilogue.admin.context.content.application;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.epilogue.admin.context.content.domain.model.TableData;
import com.epilogue.admin.context.content.domain.model.TableData.TableDataId;
import com.epilogue.admin.context.content.infrastructure.persistence.TableDataRepositoryImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 业务数据应用服务
 *
 * @author epilogue
 */
@Service
public class TableDataApplicationService {

    private final TableDataRepositoryImpl tableDataRepository;

    public TableDataApplicationService(TableDataRepositoryImpl tableDataRepository) {
        this.tableDataRepository = tableDataRepository;
    }

    public IPage<TableData> listPage(int page, int size, String keyword, String category, String status) {
        return tableDataRepository.findPage(page, size, keyword, category, status);
    }

    public TableData getById(Long id) {
        return tableDataRepository.findById(TableDataId.of(id)).orElse(null);
    }

    @Transactional
    public void create(TableData data) {
        tableDataRepository.save(data);
    }

    @Transactional
    public void update(TableData data) {
        tableDataRepository.save(data);
    }

    @Transactional
    public void delete(Long id) {
        tableDataRepository.deleteById(TableDataId.of(id));
    }
}
