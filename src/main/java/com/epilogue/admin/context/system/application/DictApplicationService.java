package com.epilogue.admin.context.system.application;

import com.epilogue.admin.context.system.domain.model.DictType;
import com.epilogue.admin.context.system.domain.model.DictData;

import java.util.List;

/**
 * 字典应用服务接口
 *
 * @author epilogue
 */
public interface DictApplicationService {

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
