package com.epilogue.admin.context.system.domain.repository;

import com.epilogue.admin.context.system.domain.model.DictType;
import com.epilogue.admin.context.system.domain.model.DictType.DictTypeId;

import java.util.List;
import java.util.Optional;

/**
 * 字典类型仓储接口
 *
 * @author epilogue
 */
public interface DictTypeRepository {

    Optional<DictType> findById(DictTypeId id);

    List<DictType> findAll();

    void save(DictType dictType);

    void deleteById(DictTypeId id);
}
