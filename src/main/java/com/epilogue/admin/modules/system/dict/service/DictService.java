package com.epilogue.admin.modules.system.dict.service;

import com.epilogue.admin.modules.system.dict.model.DictType;
import com.epilogue.admin.modules.system.dict.model.DictData;

import java.util.List;

/**
 * 字典服务接口
 *
 * @author epilogue
 */
public interface DictService {

    List<DictType> listTypes();

    void createType(DictType dictType);

    void updateType(DictType dictType);

    void deleteType(Long id);

    List<DictData> listDataByType(String dictType);

    List<DictData> listAllData();

    void createData(DictData dictData);

    void updateData(DictData dictData);

    void deleteData(Long id);
}
