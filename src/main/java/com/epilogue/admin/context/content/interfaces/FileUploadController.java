package com.epilogue.admin.context.content.interfaces;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.constant.BusinessType;
import com.epilogue.admin.common.constant.Messages;
import com.epilogue.admin.common.core.domain.ApiResponse;
import com.epilogue.admin.common.core.domain.TableDataInfo;
import com.epilogue.admin.common.exception.ServiceException;
import com.epilogue.admin.common.utils.FileUploadUtils;
import com.epilogue.admin.common.utils.SecurityUtils;
import com.epilogue.admin.context.auth.domain.model.User;
import com.epilogue.admin.context.content.application.FileApplicationService;
import com.epilogue.admin.context.content.domain.model.File;
import com.epilogue.admin.context.system.interfaces.dto.CommonPageQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
@Validated
public class FileUploadController {

    @Autowired
    private FileApplicationService fileApplicationService;

    @Operation(summary = "分页查询文件")
    @GetMapping("/list")
    public ApiResponse list(@Valid CommonPageQuery query) {
        IPage<File> page = fileApplicationService.listPage(query.getPage(), query.getSize(), query.getKeyword());
        return ApiResponse.success(new TableDataInfo(page.getTotal(), page.getRecords()));
    }

    @Operation(summary = "上传文件")
    @OperationLog(title = "文件管理", businessType = BusinessType.UPLOAD)
    @PostMapping("/upload")
    public ApiResponse upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new ServiceException(Messages.FILE_EMPTY);
        }
        FileUploadUtils.UploadResult result = FileUploadUtils.uploadWithMeta(file);
        User user = SecurityUtils.getLoginUser();
        File fileEntity = File.create(
                result.originalName(), result.fileName(), result.relativePath(),
                result.url(), result.extension(), result.contentType(),
                result.fileSize(), user == null ? null : user.getUsername());
        fileApplicationService.upload(fileEntity);
        return ApiResponse.success(fileEntity);
    }

    @Operation(summary = "删除文件记录")
    @OperationLog(title = "文件管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public ApiResponse delete(@PathVariable Long id) {
        fileApplicationService.delete(id);
        return ApiResponse.success();
    }
}
