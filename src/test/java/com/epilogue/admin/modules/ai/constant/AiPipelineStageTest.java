package com.epilogue.admin.modules.ai.constant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AI 链路阶段枚举测试。
 */
class AiPipelineStageTest {

    @Test
    @DisplayName("每个阶段的 code 非空且 progress 在 [0,100]")
    void codeAndProgressValid() {
        for (AiPipelineStage stage : AiPipelineStage.values()) {
            assertNotNull(stage.code());
            assertFalse(stage.code().isBlank());
            assertTrue(stage.progress() >= 0 && stage.progress() <= 100,
                    stage.name() + " progress 越界: " + stage.progress());
        }
    }

    @Test
    @DisplayName("code 与枚举名一致")
    void codeMatchesName() {
        assertEquals("UNDERSTAND", AiPipelineStage.UNDERSTAND.code());
        assertEquals("DONE", AiPipelineStage.DONE.code());
        assertEquals("ERROR", AiPipelineStage.ERROR.code());
    }

    @Test
    @DisplayName("终态 DONE 进度接近完成，ERROR 为 0")
    void terminalProgress() {
        assertTrue(AiPipelineStage.DONE.progress() >= 90);
        assertEquals(0, AiPipelineStage.ERROR.progress());
    }

    @Test
    @DisplayName("valueOf 可解析全部 code")
    void valueOfAll() {
        for (AiPipelineStage stage : AiPipelineStage.values()) {
            assertEquals(stage, AiPipelineStage.valueOf(stage.code()));
        }
    }
}
