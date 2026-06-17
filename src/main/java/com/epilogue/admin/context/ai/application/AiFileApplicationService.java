package com.epilogue.admin.context.ai.application;

import com.epilogue.admin.context.ai.domain.model.AiFileAnalysisResult;
import org.springframework.web.multipart.MultipartFile;

/**
 * AI 文件分析应用服务接口
 *
 * @author epilogue
 */
public interface AiFileApplicationService {

    AiFileAnalysisResult analyze(MultipartFile file);
}
