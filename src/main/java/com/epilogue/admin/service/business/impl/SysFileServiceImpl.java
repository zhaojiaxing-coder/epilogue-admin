package com.epilogue.admin.service.business.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.epilogue.admin.entity.SysFile;
import com.epilogue.admin.mapper.SysFileMapper;
import com.epilogue.admin.service.business.ISysFileService;
import org.springframework.stereotype.Service;

/**
 * 文件管理服务实现
 *
 * @author epilogue
 */
@Service
public class SysFileServiceImpl extends ServiceImpl<SysFileMapper, SysFile> implements ISysFileService {
}
