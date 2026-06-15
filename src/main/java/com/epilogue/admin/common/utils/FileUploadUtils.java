package com.epilogue.admin.common.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.epilogue.admin.common.constant.Constants;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

/**
 * 文件上传工具类
 *
 * @author epilogue
 */
public class FileUploadUtils {

    /**
     * 获取默认上传根目录
     */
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
        String originalFilename = file.getOriginalFilename();
        String extension = FileUtil.extName(originalFilename);
        String newFileName = IdUtil.fastSimpleUUID() + "." + extension;

        // 按日期分目录存储: upload/2024/06/15/uuid.jpg
        String datePath = DateUtil.today().replace("-", "/");
        String relativePath = datePath + "/" + newFileName;
        String fullPath = getDefaultBaseDir() + File.separator + relativePath;

        File dest = new File(fullPath);
        FileUtil.mkParentDirs(dest);
        file.transferTo(dest);

        return relativePath;
    }
}
