package com.epilogue.admin.modules.content.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文件数据模型，映射 sys_file 表。
 *
 * @author epilogue
 */
@Data
@TableName("sys_file")
public class File implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;
    private String originalName;
    private String fileName;
    private String filePath;
    private String fileUrl;
    private String extension;
    private String contentType;
    private Long fileSize;
    private String uploader;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic(value = "0", delval = "2")
    private String delFlag;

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
