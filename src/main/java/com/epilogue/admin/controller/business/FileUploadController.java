package com.epilogue.admin.controller.business;

import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.core.domain.AjaxResult;
import com.epilogue.admin.common.core.domain.TableDataInfo;
import com.epilogue.admin.common.utils.FileUploadUtils;
import com.epilogue.admin.common.utils.SecurityUtils;
import com.epilogue.admin.dto.CommonPageQuery;
import com.epilogue.admin.entity.SysFile;
import com.epilogue.admin.entity.SysUser;
import com.epilogue.admin.mapper.SysFileMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
public class FileUploadController {

    @Autowired
    private SysFileMapper sysFileMapper;

    @Operation(summary = "分页查询文件")
    @GetMapping("/list")
    public AjaxResult list(@Valid CommonPageQuery query) {
        LambdaQueryWrapper<SysFile> wrapper = new LambdaQueryWrapper<>();
        if (query.getKeyword() != null && !query.getKeyword().isBlank()) {
            wrapper.like(SysFile::getOriginalName, query.getKeyword());
        }
        wrapper.orderByDesc(SysFile::getCreateTime);
        IPage<SysFile> page = sysFileMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);
        return AjaxResult.success(new TableDataInfo(page.getTotal(), page.getRecords()));
    }

    /**
     * 文件上传
     *
     * @param file 上传的文件
     * @return 文件访问 URL
     */
    @Operation(summary = "上传文件")
    @OperationLog(title = "文件管理", businessType = "UPLOAD")
    @PostMapping("/upload")
    public AjaxResult upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return AjaxResult.error("上传文件不能为空");
        }
        try {
            FileUploadUtils.UploadResult result = FileUploadUtils.uploadWithMeta(file);
            SysFile fileEntity = new SysFile();
            fileEntity.setOriginalName(result.originalName());
            fileEntity.setFileName(result.fileName());
            fileEntity.setFilePath(result.relativePath());
            fileEntity.setFileUrl(result.url());
            fileEntity.setExtension(result.extension());
            fileEntity.setContentType(result.contentType());
            fileEntity.setFileSize(result.fileSize());
            SysUser user = SecurityUtils.getLoginUser();
            fileEntity.setUploader(user == null ? null : user.getUsername());
            sysFileMapper.insert(fileEntity);
            return AjaxResult.success(fileEntity);
        } catch (IOException e) {
            return AjaxResult.error("文件上传失败: " + e.getMessage());
        }
    }

    @Operation(summary = "删除文件记录")
    @OperationLog(title = "文件管理", businessType = "DELETE")
    @DeleteMapping("/{id}")
    public AjaxResult delete(@PathVariable Long id) {
        sysFileMapper.deleteById(id);
        return AjaxResult.success();
    }
}
