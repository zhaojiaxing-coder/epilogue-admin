package com.epilogue.admin.modules.content.service.impl;

import com.epilogue.admin.modules.content.service.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.epilogue.admin.modules.content.mapper.FileMapper;
import com.epilogue.admin.modules.content.model.File;
import com.epilogue.admin.modules.content.service.FileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 文件管理服务实现
 *
 * @author epilogue
 */
@Service
public class FileServiceImpl implements FileService {

    private final FileMapper fileMapper;

    public FileServiceImpl(FileMapper fileMapper) {
        this.fileMapper = fileMapper;
    }

    @Override
    public IPage<File> listPage(int page, int size, String keyword) {
        LambdaQueryWrapper<File> w = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            w.like(File::getOriginalName, keyword);
        }
        w.orderByDesc(File::getCreateTime);
        return fileMapper.selectPage(new Page<>(page, size), w);
    }

    @Override
    @Transactional
    public void upload(File file) {
        fileMapper.insert(file);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        fileMapper.deleteById(id);
    }
}
