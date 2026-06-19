package com.epilogue.admin.modules.ai.constant;

import com.epilogue.admin.common.log.OperationStatus;

/**
 * AI 历史记录执行状态。
 *
 * @author epilogue
 */
public enum AiHistoryStatus {
    /** AI 请求成功完成，可用于历史列表、工具调用状态和指标分布。 */
    SUCCESS,
    /** AI 请求失败或被安全策略拦截。 */
    FAILURE;

    public String code() {
        return name();
    }

    public static String fromOperationStatus(String status) {
        return OperationStatus.SUCCESS.equals(status) ? SUCCESS.code() : FAILURE.code();
    }
}
