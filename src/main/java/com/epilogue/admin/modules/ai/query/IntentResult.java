package com.epilogue.admin.modules.ai.query;

import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;

/**
 * AI 意图识别结果。
 *
 * @author epilogue
 */
@Getter
public class IntentResult implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String intentType;
    private final String intentLabel;
    private final double confidence;
    private final String reason;
    private final String targetAgent;

    private IntentResult(IntentType intentType, double confidence, String reason) {
        this.intentType = intentType.name();
        this.intentLabel = intentType.getLabel();
        this.confidence = confidence;
        this.reason = reason;
        this.targetAgent = intentType.getTargetAgent();
    }

    public static IntentResult of(IntentType intentType, double confidence, String reason) {
        return new IntentResult(intentType, Math.max(0, Math.min(1, confidence)), reason);
    }
}
