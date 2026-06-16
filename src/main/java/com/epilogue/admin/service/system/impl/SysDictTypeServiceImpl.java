package com.epilogue.admin.service.system.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.epilogue.admin.entity.SysDictType;
import com.epilogue.admin.mapper.SysDictTypeMapper;
import com.epilogue.admin.service.system.ISysDictTypeService;
import org.springframework.stereotype.Service;

/**
 * 字典类型服务实现
 *
 * @author epilogue
 */
@Service
public class SysDictTypeServiceImpl extends ServiceImpl<SysDictTypeMapper, SysDictType> implements ISysDictTypeService {
}
