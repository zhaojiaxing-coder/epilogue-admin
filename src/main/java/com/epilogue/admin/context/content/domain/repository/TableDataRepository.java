package com.epilogue.admin.context.content.domain.repository;

import com.epilogue.admin.context.content.domain.model.TableData;

import java.util.List;
import java.util.Optional;

/**
 * 业务数据仓储接口
 *
 * @author epilogue
 */
public interface TableDataRepository {

    Optional<TableData> findById(Long id);

    List<TableData> findAll();

    void save(TableData data);

    void deleteById(Long id);
}
