package com.epilogue.admin.common.util;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.epilogue.admin.common.foundation.Constants;
import com.epilogue.admin.common.foundation.Messages;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * 文件上传工具类
 *
 * @author epilogue
 */
public class FileUploadUtils {

    // 上传结果
    public record UploadResult(String originalName, String fileName, String relativePath,
                               String url, String extension, String contentType, long fileSize) {
    }

    // 允许上传的扩展名白名单
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "pdf", "doc", "docx", "xls", "xlsx", "txt", "zip"
    );

    // 允许上传的 MIME 类型白名单
    private static final List<String> ALLOWED_CONTENT_TYPES = Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "application/pdf",
            "application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "text/plain", "application/zip", "application/x-zip-compressed"
    );

    // 获取默认上传根目录
    public static String getDefaultBaseDir() {
        return System.getProperty("user.dir") + File.separator + Constants.UPLOAD_PATH;
    }

    /**
     * 上传文件并返回相对路径
     *
     * @param file 上传的文件
     * @return 相对路径，如 2024/06/15/uuid.jpg
     * @throws IOException IO 异常
     */
    public static String upload(MultipartFile file) throws IOException {
        return uploadWithMeta(file).url();
    }

    // 上传文件并返回完整元数据。
    public static UploadResult uploadWithMeta(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(Messages.FILE_EMPTY);
        }

        String originalFilename = file.getOriginalFilename();
        String extension = FileUtil.extName(originalFilename);

        // 校验扩展名白名单
        if (extension == null || !ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new IllegalArgumentException(Messages.UNSUPPORTED_FILE_TYPE + extension);
        }

        // 校验 MIME 类型
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException(Messages.UNSUPPORTED_FORMAT + contentType);
        }

        // 使用 UUID 作为文件名，防止路径遍历和原始文件名伪造
        String newFileName = IdUtil.fastSimpleUUID() + "." + extension.toLowerCase();

        // 按日期分目录存储: upload/2024/06/15/uuid.jpg
        String datePath = DateUtil.today().replace("-", "/");
        String relativePath = datePath + "/" + newFileName;
        String fullPath = getDefaultBaseDir() + File.separator + relativePath;

        // 规范化路径，防止路径遍历（比较时带上分隔符，避免 /app/upload 与 /app/upload_evil 前缀误判）
        File dest = new File(fullPath).getCanonicalFile();
        File baseDir = new File(getDefaultBaseDir()).getCanonicalFile();
        if (!dest.toPath().startsWith(baseDir.toPath())) {
            throw new SecurityException(Messages.ILLEGAL_PATH);
        }

        FileUtil.mkParentDirs(dest);
        file.transferTo(dest);

        String url = Constants.RESOURCE_PREFIX + "/" + relativePath;
        return new UploadResult(originalFilename, newFileName, relativePath, url,
                extension.toLowerCase(), contentType, file.getSize());
    }
}
