package com.epilogue.admin.modules.system.service.impl;

import com.epilogue.admin.modules.system.service.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.epilogue.admin.common.foundation.Constants;
import com.epilogue.admin.modules.system.mapper.DictDataMapper;
import com.epilogue.admin.modules.system.mapper.DictTypeMapper;
import com.epilogue.admin.modules.system.model.DictData;
import com.epilogue.admin.modules.system.model.DictType;
import com.epilogue.admin.modules.system.service.DictService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 字典服务实现
 *
 * @author epilogue
 */
@Service
public class DictServiceImpl implements DictService {

    private final DictTypeMapper dictTypeMapper;
    private final DictDataMapper dictDataMapper;

    public DictServiceImpl(DictTypeMapper dictTypeMapper, DictDataMapper dictDataMapper) {
        this.dictTypeMapper = dictTypeMapper;
        this.dictDataMapper = dictDataMapper;
    }

    @Override
    @Cacheable(value = "dicts", key = "'types'")
    public List<DictType> listTypes() {
        LambdaQueryWrapper<DictType> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(DictType::getCreateTime);
        return dictTypeMapper.selectList(wrapper);
    }

    @Override
    @Transactional
    @CacheEvict(value = "dicts", allEntries = true)
    public void createType(DictType dictType) {
        dictTypeMapper.insert(dictType);
    }

    @Override
    @Transactional
    @CacheEvict(value = "dicts", allEntries = true)
    public void updateType(DictType dictType) {
        dictTypeMapper.updateById(dictType);
    }

    @Override
    @Transactional
    @CacheEvict(value = "dicts", allEntries = true)
    public void deleteType(Long id) {
        // 字典值没有外键约束，只删类型会留下孤立的字典数据：
        // 同名字典类型后来被重建时，会把这些历史字典值一起"复活"出来。
        DictType type = dictTypeMapper.selectById(id);
        if (type != null && type.getDictType() != null && !type.getDictType().isBlank()) {
            dictDataMapper.delete(new LambdaQueryWrapper<DictData>()
                    .eq(DictData::getDictType, type.getDictType()));
        }
        dictTypeMapper.deleteById(id);
    }

    @Override
    @Cacheable(value = "dicts", key = "'data:' + #dictType")
    public List<DictData> listDataByType(String dictType) {
        LambdaQueryWrapper<DictData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DictData::getDictType, dictType)
                .eq(DictData::getStatus, Constants.STATUS_NORMAL)
                .orderByAsc(DictData::getSort);
        return dictDataMapper.selectList(wrapper);
    }

    @Override
    @Cacheable(value = "dicts", key = "'data:all'")
    public List<DictData> listAllData() {
        LambdaQueryWrapper<DictData> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(DictData::getSort).orderByDesc(DictData::getCreateTime);
        return dictDataMapper.selectList(wrapper);
    }

    @Override
    @Transactional
    @CacheEvict(value = "dicts", allEntries = true)
    public void createData(DictData dictData) {
        dictDataMapper.insert(dictData);
    }

    @Override
    @Transactional
    @CacheEvict(value = "dicts", allEntries = true)
    public void updateData(DictData dictData) {
        dictDataMapper.updateById(dictData);
    }

    @Override
    @Transactional
    @CacheEvict(value = "dicts", allEntries = true)
    public void deleteData(Long id) {
        dictDataMapper.deleteById(id);
    }
}
