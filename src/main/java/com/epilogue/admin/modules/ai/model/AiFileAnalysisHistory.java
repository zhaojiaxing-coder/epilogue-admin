package com.epilogue.admin.modules.ai.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * AI 文件分析历史模型。
 *
 * @author epilogue
 */
@Data
@TableName("ai_file_analysis_history")
public class AiFileAnalysisHistory implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private String fileHash;
    private String ocrText;
    private String description;
    private String summary;
    private Long durationMs;
    private String status;
    private String errorMessage;
    private LocalDateTime createTime;
}
