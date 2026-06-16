package com.epilogue.admin.context.system.domain.repository;

import com.epilogue.admin.context.system.domain.model.DictData;
import com.epilogue.admin.context.system.domain.model.DictData.DictDataId;

import java.util.List;
import java.util.Optional;

/**
 * 字典数据仓储接口
 *
 * @author epilogue
 */
public interface DictDataRepository {

    Optional<DictData> findById(DictDataId id);

    List<DictData> findByDictType(String dictType);

    List<DictData> findAll();

    void save(DictData dictData);

    void deleteById(DictDataId id);
}
