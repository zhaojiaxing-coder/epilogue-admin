package com.epilogue.admin.modules.content.service;

import com.epilogue.admin.modules.content.service.impl.FileServiceImpl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.epilogue.admin.modules.content.mapper.FileMapper;
import com.epilogue.admin.modules.content.model.File;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 文件服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class FileServiceImplTest {

    @Mock
    private FileMapper fileMapper;

    @InjectMocks
    private FileServiceImpl fileService;

    private File sampleFile;

    @BeforeEach
    void setUp() {
        sampleFile = File.create("test.txt", "uuid-test.txt", "/upload/test.txt",
                "/profile/test.txt", "txt", "text/plain", 1024L, "admin");
        sampleFile.setId(1L);
    }

    @Test
    @DisplayName("分页查询 - 无条件")
    void listPage_noCondition() {
        Page<File> page = new Page<>(1, 10);
        page.setRecords(Collections.singletonList(sampleFile));
        page.setTotal(1);
        when(fileMapper.selectPage(any(Page.class), any())).thenReturn(page);

        IPage<File> result = fileService.listPage(1, 10, null);

        assertEquals(1, result.getTotal());
        assertEquals("test.txt", result.getRecords().get(0).getOriginalName());
    }

    @Test
    @DisplayName("分页查询 - 带关键词")
    void listPage_withKeyword() {
        Page<File> page = new Page<>(1, 10);
        page.setRecords(Collections.singletonList(sampleFile));
        page.setTotal(1);
        when(fileMapper.selectPage(any(Page.class), any())).thenReturn(page);

        IPage<File> result = fileService.listPage(1, 10, "test");

        assertEquals(1, result.getTotal());
    }

    @Test
    @DisplayName("上传文件")
    void upload() {
        when(fileMapper.insert(any(File.class))).thenReturn(1);

        fileService.upload(sampleFile);

        verify(fileMapper).insert(sampleFile);
    }

    @Test
    @DisplayName("删除文件")
    void delete() {
        when(fileMapper.deleteById(1L)).thenReturn(1);

        fileService.delete(1L);

        verify(fileMapper).deleteById(1L);
    }
}
