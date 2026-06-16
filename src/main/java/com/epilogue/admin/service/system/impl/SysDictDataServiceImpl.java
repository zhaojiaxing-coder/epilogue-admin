package com.epilogue.admin.service.system.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.epilogue.admin.entity.SysDictData;
import com.epilogue.admin.mapper.SysDictDataMapper;
import com.epilogue.admin.service.system.ISysDictDataService;
import org.springframework.stereotype.Service;

/**
 * 字典数据服务实现
 *
 * @author epilogue
 */
@Service
public class SysDictDataServiceImpl extends ServiceImpl<SysDictDataMapper, SysDictData> implements ISysDictDataService {
}
