package com.epilogue.admin.modules.ai.service;

import com.epilogue.admin.modules.ai.model.AiFileAnalysisResult;
import org.springframework.web.multipart.MultipartFile;

/**
 * AI 文件分析服务
 *
 * @author epilogue
 */
public interface AiFileService {

    AiFileAnalysisResult analyze(MultipartFile file);
}
