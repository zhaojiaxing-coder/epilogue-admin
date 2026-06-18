package com.epilogue.admin.modules.content.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.epilogue.admin.modules.content.model.File;

/**
 * 文件管理服务接口
 *
 * @author epilogue
 */
public interface FileService {

    IPage<File> listPage(int page, int size, String keyword);

    void upload(File file);

    void delete(Long id);
}
