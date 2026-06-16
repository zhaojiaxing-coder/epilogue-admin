package com.epilogue.admin.context.content.application;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.epilogue.admin.context.content.domain.model.File;

/**
 * 文件管理应用服务接口
 *
 * @author epilogue
 */
public interface FileApplicationService {

    IPage<File> listPage(int page, int size, String keyword);

    void upload(File file);

    void delete(Long id);
}
