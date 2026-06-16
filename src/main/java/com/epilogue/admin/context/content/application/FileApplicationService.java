package com.epilogue.admin.context.content.application;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.epilogue.admin.context.content.domain.model.File;
import com.epilogue.admin.context.content.domain.model.File.FileId;
import com.epilogue.admin.context.content.infrastructure.persistence.FileRepositoryImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 文件管理应用服务
 *
 * @author epilogue
 */
@Service
public class FileApplicationService {

    private final FileRepositoryImpl fileRepository;

    public FileApplicationService(FileRepositoryImpl fileRepository) {
        this.fileRepository = fileRepository;
    }

    public IPage<File> listPage(int page, int size, String keyword) {
        return fileRepository.findPage(page, size, keyword);
    }

    @Transactional
    public void upload(File file) {
        fileRepository.save(file);
    }

    @Transactional
    public void delete(Long id) {
        fileRepository.deleteById(FileId.of(id));
    }
}
