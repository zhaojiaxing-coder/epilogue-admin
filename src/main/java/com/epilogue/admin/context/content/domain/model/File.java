package com.epilogue.admin.context.content.domain.model;

import com.epilogue.admin.shared.domain.AggregateRoot;
import com.epilogue.admin.shared.domain.Identifier;

import java.time.LocalDateTime;

/**
 * 文件聚合根
 *
 * @author epilogue
 */
public class File extends AggregateRoot<File.FileId> {

    private FileId id;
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

    @Override
    public FileId getId() { return id; }
    public void setId(FileId id) { this.id = id; }
    public String getOriginalName() { return originalName; }
    public void setOriginalName(String originalName) { this.originalName = originalName; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
    public String getExtension() { return extension; }
    public void setExtension(String extension) { this.extension = extension; }
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }
    public String getUploader() { return uploader; }
    public void setUploader(String uploader) { this.uploader = uploader; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    public static class FileId extends Identifier {
        public FileId(String value) { super(value); }
        public static FileId of(Long id) { return new FileId(String.valueOf(id)); }
        public Long toLong() { return Long.valueOf(getValue()); }
    }
}
