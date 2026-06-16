package com.epilogue.admin.context.system.application.impl;

import com.epilogue.admin.context.system.application.DictApplicationService;
import com.epilogue.admin.context.system.domain.model.DictType;
import com.epilogue.admin.context.system.domain.model.DictData;
import com.epilogue.admin.context.system.domain.repository.DictTypeRepository;
import com.epilogue.admin.context.system.domain.repository.DictDataRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 字典应用服务实现
 *
 * @author epilogue
 */
@Service
public class DictApplicationServiceImpl implements DictApplicationService {

    private final DictTypeRepository dictTypeRepository;
    private final DictDataRepository dictDataRepository;

    public DictApplicationServiceImpl(DictTypeRepository dictTypeRepository, DictDataRepository dictDataRepository) {
        this.dictTypeRepository = dictTypeRepository;
        this.dictDataRepository = dictDataRepository;
    }

    @Override
    @Cacheable(value = "dicts", key = "'types'")
    public List<DictType> listTypes() {
        return dictTypeRepository.findAll();
    }

    @Override
    @Transactional
    @CacheEvict(value = "dicts", allEntries = true)
    public void createType(DictType dictType) {
        dictTypeRepository.save(dictType);
    }

    @Override
    @Transactional
    @CacheEvict(value = "dicts", allEntries = true)
    public void updateType(DictType dictType) {
        dictTypeRepository.save(dictType);
    }

    @Override
    @Transactional
    @CacheEvict(value = "dicts", allEntries = true)
    public void deleteType(Long id) {
        dictTypeRepository.deleteById(id);
    }

    @Override
    @Cacheable(value = "dicts", key = "'data:' + #dictType")
    public List<DictData> listDataByType(String dictType) {
        return dictDataRepository.findByDictType(dictType);
    }

    @Override
    @Cacheable(value = "dicts", key = "'data:all'")
    public List<DictData> listAllData() {
        return dictDataRepository.findAll();
    }

    @Override
    @Transactional
    @CacheEvict(value = "dicts", allEntries = true)
    public void createData(DictData dictData) {
        dictDataRepository.save(dictData);
    }

    @Override
    @Transactional
    @CacheEvict(value = "dicts", allEntries = true)
    public void updateData(DictData dictData) {
        dictDataRepository.save(dictData);
    }

    @Override
    @Transactional
    @CacheEvict(value = "dicts", allEntries = true)
    public void deleteData(Long id) {
        dictDataRepository.deleteById(id);
    }
}
