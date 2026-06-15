package com.epilogue.admin.controller.business;

import com.epilogue.admin.common.core.domain.AjaxResult;
import com.epilogue.admin.common.utils.FileUploadUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 文件上传控制器
 *
 * @author epilogue
 */
@Tag(name = "文件管理", description = "文件上传接口")
@RestController
@RequestMapping("/api/file")
public class FileUploadController {

    /**
     * 文件上传
     *
     * @param file 上传的文件
     * @return 文件访问 URL
     */
    @Operation(summary = "上传文件")
    @PostMapping("/upload")
    public AjaxResult upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return AjaxResult.error("上传文件不能为空");
        }
        try {
            String relativePath = FileUploadUtils.upload(file);
            // 返回可访问的 URL
            String url = "/profile/" + relativePath;
            return AjaxResult.success(url);
        } catch (IOException e) {
            return AjaxResult.error("文件上传失败: " + e.getMessage());
        }
    }
}
