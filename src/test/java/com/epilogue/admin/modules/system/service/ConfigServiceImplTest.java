package com.epilogue.admin.modules.system.service;

import com.epilogue.admin.modules.system.service.impl.ConfigServiceImpl;

import com.epilogue.admin.modules.system.mapper.ConfigMapper;
import com.epilogue.admin.modules.system.model.Config;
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
 * 参数配置服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class ConfigServiceImplTest {

    @Mock
    private ConfigMapper configMapper;

    @InjectMocks
    private ConfigServiceImpl configService;

    private Config sampleConfig;

    @BeforeEach
    void setUp() {
        sampleConfig = new Config();
        sampleConfig.setId(1L);
        sampleConfig.setConfigKey("site.name");
        sampleConfig.setConfigValue("Epilogue Admin");
        sampleConfig.setConfigName("站点名称");
    }

    @Test
    @DisplayName("查询全部配置")
    void listAll() {
        when(configMapper.selectList(any())).thenReturn(Collections.singletonList(sampleConfig));

        List<Config> result = configService.listAll();

        assertEquals(1, result.size());
        assertEquals("site.name", result.get(0).getConfigKey());
    }

    @Test
    @DisplayName("根据键名查询 - 存在")
    void getValueByKey_exists() {
        when(configMapper.selectOne(any())).thenReturn(sampleConfig);

        String value = configService.getValueByKey("site.name");

        assertEquals("Epilogue Admin", value);
    }

    @Test
    @DisplayName("根据键名查询 - 不存在")
    void getValueByKey_notExists() {
        when(configMapper.selectOne(any())).thenReturn(null);

        String value = configService.getValueByKey("not.exists");

        assertNull(value);
    }

    @Test
    @DisplayName("新增配置")
    void create() {
        when(configMapper.insert(any(Config.class))).thenReturn(1);

        configService.create(sampleConfig);

        verify(configMapper).insert(sampleConfig);
    }

    @Test
    @DisplayName("更新配置")
    void update() {
        when(configMapper.updateById(any(Config.class))).thenReturn(1);

        configService.update(sampleConfig);

        verify(configMapper).updateById(sampleConfig);
    }

    @Test
    @DisplayName("删除配置")
    void delete() {
        when(configMapper.deleteById(1L)).thenReturn(1);

        configService.delete(1L);

        verify(configMapper).deleteById(1L);
    }
}
