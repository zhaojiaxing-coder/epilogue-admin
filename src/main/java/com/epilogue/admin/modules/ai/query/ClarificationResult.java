package com.epilogue.admin.modules.ai.query;

import java.util.List;

/**
 * 澄清式对话结果。
 *
 * @author epilogue
 */
public record ClarificationResult(String question, List<String> options) {
}
