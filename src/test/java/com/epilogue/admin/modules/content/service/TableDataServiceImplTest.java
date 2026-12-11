package com.epilogue.admin.modules.content.service;

import com.epilogue.admin.modules.content.service.impl.TableDataServiceImpl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.epilogue.admin.modules.content.dto.TableDataQuery;
import com.epilogue.admin.modules.content.mapper.TableDataMapper;
import com.epilogue.admin.modules.content.model.TableData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * 业务数据服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class TableDataServiceImplTest {

    @Mock
    private TableDataMapper tableDataMapper;

    @InjectMocks
    private TableDataServiceImpl tableDataService;

    private TableData sampleData;

    @BeforeEach
    void setUp() {
        sampleData = new TableData();
        sampleData.setId(1L);
        sampleData.setName("测试数据");
        sampleData.setCategory("A类");
        sampleData.setAmount(new BigDecimal("100.00"));
        sampleData.setStatus("已完成");
        sampleData.setDate(LocalDate.now());
    }

    @Test
    @DisplayName("分页查询 - 无条件")
    void listPage_noCondition() {
        Page<TableData> page = new Page<>(1, 10);
        page.setRecords(Collections.singletonList(sampleData));
        page.setTotal(1);
        when(tableDataMapper.selectPage(any(Page.class), any())).thenReturn(page);

        IPage<TableData> result = tableDataService.listPage(new TableDataQuery());

        assertEquals(1, result.getTotal());
        assertEquals("测试数据", result.getRecords().get(0).getName());
        verify(tableDataMapper).selectPage(any(Page.class), any());
    }

    @Test
    @DisplayName("分页查询 - 带全部条件")
    void listPage_withAllConditions() {
        Page<TableData> page = new Page<>(1, 10);
        page.setRecords(Collections.singletonList(sampleData));
        page.setTotal(1);
        when(tableDataMapper.selectPage(any(Page.class), any())).thenReturn(page);

        TableDataQuery query = new TableDataQuery();
        query.setKeyword("测试");
        query.setCategory("A类");
        query.setStatus("已完成");
        IPage<TableData> result = tableDataService.listPage(query);

        assertEquals(1, result.getTotal());
        verify(tableDataMapper).selectPage(any(Page.class), any());
    }

    @Test
    @DisplayName("根据ID查询 - 存在")
    void getById_exists() {
        when(tableDataMapper.selectById(1L)).thenReturn(sampleData);

        TableData result = tableDataService.getById(1L);

        assertNotNull(result);
        assertEquals("测试数据", result.getName());
    }

    @Test
    @DisplayName("根据ID查询 - 不存在")
    void getById_notExists() {
        when(tableDataMapper.selectById(99L)).thenReturn(null);

        TableData result = tableDataService.getById(99L);

        assertNull(result);
    }

    @Test
    @DisplayName("新增记录")
    void create() {
        when(tableDataMapper.insert(any(TableData.class))).thenReturn(1);

        tableDataService.create(sampleData);

        verify(tableDataMapper).insert(sampleData);
    }

    @Test
    @DisplayName("更新记录")
    void update() {
        when(tableDataMapper.updateById(any(TableData.class))).thenReturn(1);

        tableDataService.update(sampleData);

        verify(tableDataMapper).updateById(sampleData);
    }

    @Test
    @DisplayName("删除记录")
    void delete() {
        when(tableDataMapper.deleteById(1L)).thenReturn(1);

        tableDataService.delete(1L);

        verify(tableDataMapper).deleteById(1L);
    }
}
