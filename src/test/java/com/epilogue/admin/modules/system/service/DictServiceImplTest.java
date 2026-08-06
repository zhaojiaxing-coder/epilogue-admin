package com.epilogue.admin.modules.system.service;

import com.epilogue.admin.modules.system.service.impl.DictServiceImpl;

import com.epilogue.admin.modules.system.mapper.DictDataMapper;
import com.epilogue.admin.modules.system.mapper.DictTypeMapper;
import com.epilogue.admin.modules.system.model.DictData;
import com.epilogue.admin.modules.system.model.DictType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 字典服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class DictServiceImplTest {

    @Mock
    private DictTypeMapper dictTypeMapper;

    @Mock
    private DictDataMapper dictDataMapper;

    @InjectMocks
    private DictServiceImpl dictService;

    private DictType sampleType;
    private DictData sampleData;

    @BeforeEach
    void setUp() {
        sampleType = new DictType();
        sampleType.setId(1L);
        sampleType.setDictName("状态");
        sampleType.setDictType("status");

        sampleData = DictData.create("status", "启用", "1", 1);
    }

    // ---- 字典类型 ----

    @Test
    @DisplayName("查询字典类型列表")
    void listTypes() {
        when(dictTypeMapper.selectList(any())).thenReturn(Collections.singletonList(sampleType));

        List<DictType> result = dictService.listTypes();

        assertEquals(1, result.size());
        assertEquals("status", result.get(0).getDictType());
    }

    @Test
    @DisplayName("新增字典类型")
    void createType() {
        when(dictTypeMapper.insert(any(DictType.class))).thenReturn(1);

        dictService.createType(sampleType);

        verify(dictTypeMapper).insert(sampleType);
    }

    @Test
    @DisplayName("更新字典类型")
    void updateType() {
        when(dictTypeMapper.updateById(any(DictType.class))).thenReturn(1);

        dictService.updateType(sampleType);

        verify(dictTypeMapper).updateById(sampleType);
    }

    @Test
    @DisplayName("删除字典类型")
    void deleteType() {
        when(dictTypeMapper.deleteById(1L)).thenReturn(1);

        dictService.deleteType(1L);

        verify(dictTypeMapper).deleteById(1L);
    }

    // ---- 字典数据 ----

    @Test
    @DisplayName("根据类型查询字典数据")
    void listDataByType() {
        when(dictDataMapper.selectList(any())).thenReturn(Collections.singletonList(sampleData));

        List<DictData> result = dictService.listDataByType("status");

        assertEquals(1, result.size());
        assertEquals("启用", result.get(0).getLabel());
    }

    @Test
    @DisplayName("查询全部字典数据")
    void listAllData() {
        when(dictDataMapper.selectList(any())).thenReturn(Arrays.asList(sampleData));

        List<DictData> result = dictService.listAllData();

        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("新增字典数据")
    void createData() {
        when(dictDataMapper.insert(any(DictData.class))).thenReturn(1);

        dictService.createData(sampleData);

        verify(dictDataMapper).insert(sampleData);
    }

    @Test
    @DisplayName("更新字典数据")
    void updateData() {
        when(dictDataMapper.updateById(any(DictData.class))).thenReturn(1);

        dictService.updateData(sampleData);

        verify(dictDataMapper).updateById(sampleData);
    }

    @Test
    @DisplayName("删除字典数据")
    void deleteData() {
        when(dictDataMapper.deleteById(1L)).thenReturn(1);

        dictService.deleteData(1L);

        verify(dictDataMapper).deleteById(1L);
    }
}
