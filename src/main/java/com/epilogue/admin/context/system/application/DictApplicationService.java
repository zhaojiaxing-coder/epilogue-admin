package com.epilogue.admin.context.system.application;

import com.epilogue.admin.context.system.domain.model.DictType;
import com.epilogue.admin.context.system.domain.model.DictType.DictTypeId;
import com.epilogue.admin.context.system.domain.model.DictData;
import com.epilogue.admin.context.system.domain.model.DictData.DictDataId;
import com.epilogue.admin.context.system.domain.repository.DictTypeRepository;
import com.epilogue.admin.context.system.domain.repository.DictDataRepository;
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

    public List<DictType> listTypes() {
        return dictTypeRepository.findAll();
    }

    @Transactional
    public void createType(DictType dictType) {
        dictTypeRepository.save(dictType);
    }

    @Transactional
    public void updateType(DictType dictType) {
        dictTypeRepository.save(dictType);
    }

    @Transactional
    public void deleteType(Long id) {
        dictTypeRepository.deleteById(DictTypeId.of(id));
    }

    // ---- 字典数据 ----

    public List<DictData> listDataByType(String dictType) {
        return dictDataRepository.findByDictType(dictType);
    }

    public List<DictData> listAllData() {
        return dictDataRepository.findAll();
    }

    @Transactional
    public void createData(DictData dictData) {
        dictDataRepository.save(dictData);
    }

    @Transactional
    public void updateData(DictData dictData) {
        dictDataRepository.save(dictData);
    }

    @Transactional
    public void deleteData(Long id) {
        dictDataRepository.deleteById(DictDataId.of(id));
    }
}
