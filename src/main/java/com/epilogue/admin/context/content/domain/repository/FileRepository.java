package com.epilogue.admin.context.content.domain.repository;

import com.epilogue.admin.context.content.domain.model.File;

import java.util.List;
import java.util.Optional;

/**
 * 文件仓储接口
 *
 * @author epilogue
 */
public interface FileRepository {

    Optional<File> findById(Long id);

    List<File> findAll();

    void save(File file);

    void deleteById(Long id);
}
