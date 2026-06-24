package com.epilogue.admin.modules.content.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.epilogue.admin.common.foundation.BaseEntity;
import lombok.Data;

/**
 * 文件数据模型，映射 sys_file 表。
 *
 * @author epilogue
 */
@Data
@TableName("sys_file")
public class File extends BaseEntity {

    private String originalName;
    private String fileName;
    private String filePath;
    private String fileUrl;
    private String extension;
    private String contentType;
    private Long fileSize;
    private String uploader;

    public static File create(String originalName, String fileName, String filePath,
                              String fileUrl, String extension, String contentType,
                              Long fileSize, String uploader) {
        File file = new File();
        file.originalName = originalName;
        file.fileName = fileName;
        file.filePath = filePath;
        file.fileUrl = fileUrl;
        file.extension = extension;
        file.contentType = contentType;
        file.fileSize = fileSize;
        file.uploader = uploader;
        return file;
    }

}
