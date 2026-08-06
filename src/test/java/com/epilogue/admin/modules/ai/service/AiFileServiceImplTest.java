package com.epilogue.admin.modules.ai.service;

import com.epilogue.admin.modules.ai.service.impl.AiFileServiceImpl;

import com.epilogue.admin.modules.ai.provider.QwenVlProvider;
import com.epilogue.admin.modules.ai.runtime.AiMetricsService;
import com.epilogue.admin.modules.ai.mapper.AiFileAnalysisHistoryMapper;
import com.epilogue.admin.modules.ai.model.AiFileAnalysisHistory;
import com.epilogue.admin.modules.ai.model.AiFileAnalysisResult;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.common.security.AuthenticationContextHolder;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiFileServiceImplTest {

    private QwenVlProvider qwenVlProvider;
    private AiMetricsService metricsService;
    private AiFileAnalysisHistoryMapper historyMapper;
    private ObjectMapper objectMapper;
    private AiFileServiceImpl fileService;

    @BeforeEach
    void setUp() {
        qwenVlProvider = mock(QwenVlProvider.class);
        metricsService = mock(AiMetricsService.class);
        historyMapper = mock(AiFileAnalysisHistoryMapper.class);
        objectMapper = new ObjectMapper();
        fileService = new AiFileServiceImpl(qwenVlProvider, objectMapper, metricsService, historyMapper);

        User user = new User();
        user.setId(1001L);
        user.setUsername("tester");
        AuthenticationContextHolder.setContext(user);
    }

    @AfterEach
    void tearDown() {
        AuthenticationContextHolder.clearContext();
    }

    @Test
    @DisplayName("魔数校验要求 WebP 同时具备 RIFF 与 WEBP 标识")
    void validateWebpMagicBytes() {
        byte[] webp = new byte[]{
                0x52, 0x49, 0x46, 0x46,
                0x10, 0x00, 0x00, 0x00,
                0x57, 0x45, 0x42, 0x50
        };
        byte[] riffButNotWebp = new byte[]{
                0x52, 0x49, 0x46, 0x46,
                0x10, 0x00, 0x00, 0x00,
                0x41, 0x56, 0x49, 0x20
        };

        assertDoesNotThrow(() -> fileService.validateMagicBytes(webp, "image/webp"));
        assertThrows(IllegalArgumentException.class,
                () -> fileService.validateMagicBytes(riffButNotWebp, "image/webp"));
    }

    @Test
    @DisplayName("文件分析成功时持久化成功历史与文件哈希")
    void saveSuccessHistory() throws Exception {
        when(qwenVlProvider.analyzeFile(anyString(), anyString(), anyString())).thenReturn(objectMapper.readTree("""
                {
                  "choices": [
                    {"message": {"content": "{\\\"ocrText\\\":\\\"hello\\\",\\\"description\\\":\\\"desc\\\",\\\"summary\\\":\\\"sum\\\"}"}}
                  ]
                }
                """));
        MockMultipartFile file = new MockMultipartFile(
                "file", "report.pdf", "application/pdf", "%PDF-1.7\nbody".getBytes()
        );

        AiFileAnalysisResult result = fileService.analyze(file);

        assertEquals("hello", result.getOcrText());
        assertEquals("desc", result.getDescription());
        assertEquals("sum", result.getSummary());
        assertEquals(5, result.getToolCalls().size());
        assertEquals("validate_file_metadata", result.getToolCalls().get(0).getToolName());
        assertEquals("parse_file_insight", result.getToolCalls().get(4).getToolName());
        ArgumentCaptor<AiFileAnalysisHistory> captor = ArgumentCaptor.forClass(AiFileAnalysisHistory.class);
        verify(historyMapper).insert(captor.capture());
        AiFileAnalysisHistory history = captor.getValue();
        assertEquals(1001L, history.getUserId());
        assertEquals("report.pdf", history.getFileName());
        assertEquals("application/pdf", history.getFileType());
        assertEquals("SUCCESS", history.getStatus());
        assertEquals("hello", history.getOcrText());
        assertEquals("sum", history.getSummary());
        assertNotNull(history.getDurationMs());
        assertNotNull(history.getCreateTime());
        assertNotNull(history.getFileHash());
        assertEquals(64, history.getFileHash().length());
        verify(metricsService).recordToolCalls(anyList());
    }

    @Test
    @DisplayName("文件分析失败时持久化失败历史并记录失败指标")
    void saveFailureHistory() {
        when(qwenVlProvider.analyzeFile(anyString(), anyString(), anyString()))
                .thenThrow(new RuntimeException("model down"));
        MockMultipartFile file = new MockMultipartFile(
                "file", "report.pdf", "application/pdf", "%PDF-1.7\nbody".getBytes()
        );

        RuntimeException ex = assertThrows(RuntimeException.class, () -> fileService.analyze(file));

        assertEquals("model down", ex.getMessage());
        ArgumentCaptor<AiFileAnalysisHistory> captor = ArgumentCaptor.forClass(AiFileAnalysisHistory.class);
        verify(historyMapper).insert(captor.capture());
        AiFileAnalysisHistory history = captor.getValue();
        assertEquals("FAILURE", history.getStatus());
        assertEquals("model down", history.getErrorMessage());
        assertTrue(history.getFileHash().length() == 64);
        verify(metricsService).recordAiFailure("文件分析失败：model down");
        verify(metricsService).recordToolCalls(anyList());
    }
}
