package com.epilogue.admin.context.system.application;

import com.epilogue.admin.context.system.domain.model.DictType;
import com.epilogue.admin.context.system.domain.model.DictType.DictTypeId;
import com.epilogue.admin.context.system.domain.model.DictData;
import com.epilogue.admin.context.system.domain.model.DictData.DictDataId;
import com.epilogue.admin.context.system.domain.repository.DictTypeRepository;
import com.epilogue.admin.context.system.domain.repository.DictDataRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 字典应用服务
 *
 * @author epilogue
 */
@Service
public class DictApplicationService {

    private final DictTypeRepository dictTypeRepository;
    private final DictDataRepository dictDataRepository;

    public DictApplicationService(DictTypeRepository dictTypeRepository, DictDataRepository dictDataRepository) {
        this.dictTypeRepository = dictTypeRepository;
        this.dictDataRepository = dictDataRepository;
    }

    // ---- 字典类型 ----

    @Cacheable(value = "dicts", key = "'types'")
    public List<DictType> listTypes() {
        return dictTypeRepository.findAll();
    }

    @Transactional
    @CacheEvict(value = "dicts", allEntries = true)
    public void createType(DictType dictType) {
        dictTypeRepository.save(dictType);
    }

    @Transactional
    @CacheEvict(value = "dicts", allEntries = true)
    public void updateType(DictType dictType) {
        dictTypeRepository.save(dictType);
    }

    @Transactional
    @CacheEvict(value = "dicts", allEntries = true)
    public void deleteType(Long id) {
        dictTypeRepository.deleteById(DictTypeId.of(id));
    }

    // ---- 字典数据 ----

    @Cacheable(value = "dicts", key = "'data:' + #dictType")
    public List<DictData> listDataByType(String dictType) {
        return dictDataRepository.findByDictType(dictType);
    }

    @Cacheable(value = "dicts", key = "'data:all'")
    public List<DictData> listAllData() {
        return dictDataRepository.findAll();
    }

    @Transactional
    @CacheEvict(value = "dicts", allEntries = true)
    public void createData(DictData dictData) {
        dictDataRepository.save(dictData);
    }

    @Transactional
    @CacheEvict(value = "dicts", allEntries = true)
    public void updateData(DictData dictData) {
        dictDataRepository.save(dictData);
    }

    @Transactional
    @CacheEvict(value = "dicts", allEntries = true)
    public void deleteData(Long id) {
        dictDataRepository.deleteById(DictDataId.of(id));
    }
}
