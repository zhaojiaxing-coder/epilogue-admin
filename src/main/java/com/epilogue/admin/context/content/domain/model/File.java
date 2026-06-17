package com.epilogue.admin.context.content.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文件领域模型
 *
 * @author epilogue
 */
@Getter
@Setter
public class File implements Serializable {

    private Long id;
    private String originalName;
    private String fileName;
    private String filePath;
    private String fileUrl;
    private String extension;
    private String contentType;
    private Long fileSize;
    private String uploader;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public File() {}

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
        file.createTime = LocalDateTime.now();
        file.updateTime = LocalDateTime.now();
        return file;
    }

}
