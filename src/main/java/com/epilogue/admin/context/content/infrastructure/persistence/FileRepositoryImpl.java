package com.epilogue.admin.context.content.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.epilogue.admin.context.content.domain.model.File;
import com.epilogue.admin.context.content.domain.repository.FileRepository;
import com.epilogue.admin.context.content.infrastructure.persistence.mapper.FilePOMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class FileRepositoryImpl implements FileRepository {

    private final FilePOMapper mapper;

    public FileRepositoryImpl(FilePOMapper mapper) { this.mapper = mapper; }

    @Override
    public Optional<File> findById(Long id) {
        return Optional.ofNullable(mapper.selectById(id)).map(this::toDomain);
    }

    @Override
    public List<File> findAll() {
        LambdaQueryWrapper<FilePO> w = new LambdaQueryWrapper<>();
        w.orderByDesc(FilePO::getCreateTime);
        return mapper.selectList(w).stream().map(this::toDomain).collect(Collectors.toList());
    }

    public IPage<File> findPage(int page, int size, String keyword) {
        LambdaQueryWrapper<FilePO> w = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            w.like(FilePO::getOriginalName, keyword);
        }
        w.orderByDesc(FilePO::getCreateTime);
        IPage<FilePO> poPage = mapper.selectPage(new Page<>(page, size), w);
        return poPage.convert(this::toDomain);
    }

    @Override
    public void save(File file) {
        FilePO po = toPO(file);
        if (file.getId() != null && mapper.selectById(file.getId()) != null) {
            mapper.updateById(po);
        } else {
            mapper.insert(po);
        }
    }

    @Override
    public void deleteById(Long id) { mapper.deleteById(id); }

    private File toDomain(FilePO po) {
        File f = new File();
        f.setId(po.getId());
        f.setOriginalName(po.getOriginalName());
        f.setFileName(po.getFileName());
        f.setFilePath(po.getFilePath());
        f.setFileUrl(po.getFileUrl());
        f.setExtension(po.getExtension());
        f.setContentType(po.getContentType());
        f.setFileSize(po.getFileSize());
        f.setUploader(po.getUploader());
        f.setCreateTime(po.getCreateTime());
        f.setUpdateTime(po.getUpdateTime());
        return f;
    }

    private FilePO toPO(File f) {
        FilePO po = new FilePO();
        if (f.getId() != null) po.setId(f.getId());
        po.setOriginalName(f.getOriginalName());
        po.setFileName(f.getFileName());
        po.setFilePath(f.getFilePath());
        po.setFileUrl(f.getFileUrl());
        po.setExtension(f.getExtension());
        po.setContentType(f.getContentType());
        po.setFileSize(f.getFileSize());
        po.setUploader(f.getUploader());
        po.setCreateTime(f.getCreateTime());
        po.setUpdateTime(f.getUpdateTime());
        return po;
    }
}
