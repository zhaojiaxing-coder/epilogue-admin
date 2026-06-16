package com.epilogue.admin.context.content.application.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.epilogue.admin.context.content.application.FileApplicationService;
import com.epilogue.admin.context.content.domain.model.File;
import com.epilogue.admin.context.content.domain.repository.FileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 文件管理应用服务实现
 *
 * @author epilogue
 */
@Service
public class FileApplicationServiceImpl implements FileApplicationService {

    private final FileRepository fileRepository;

    public FileApplicationServiceImpl(FileRepository fileRepository) {
        this.fileRepository = fileRepository;
    }

    @Override
    public IPage<File> listPage(int page, int size, String keyword) {
        return ((com.epilogue.admin.context.content.infrastructure.persistence.FileRepositoryImpl) fileRepository)
                .findPage(page, size, keyword);
    }

    @Override
    @Transactional
    public void upload(File file) {
        fileRepository.save(file);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        fileRepository.deleteById(id);
    }
}
