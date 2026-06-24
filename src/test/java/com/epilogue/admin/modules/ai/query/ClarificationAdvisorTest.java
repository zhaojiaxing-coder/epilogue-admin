package com.epilogue.admin.modules.ai.query;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClarificationAdvisorTest {

    private final ClarificationAdvisor advisor = new ClarificationAdvisor();

    @Test
    @DisplayName("模糊数据问题返回澄清选项")
    void adviseVagueQuestion() {
        IntentResult intent = IntentResult.of(IntentType.DATA_QUERY, 0.7, "data");

        Optional<ClarificationResult> result = advisor.advise("最近的数据怎么样", intent);

        assertTrue(result.isPresent());
        assertFalse(result.get().options().isEmpty());
    }

    @Test
    @DisplayName("明确统计问题不触发澄清")
    void skipClearQuestion() {
        IntentResult intent = IntentResult.of(IntentType.DATA_QUERY, 0.8, "data");

        Optional<ClarificationResult> result = advisor.advise("按分类统计金额总和", intent);

        assertTrue(result.isEmpty());
    }
}
