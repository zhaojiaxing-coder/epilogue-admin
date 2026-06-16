package com.epilogue.admin.service.system.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.epilogue.admin.entity.SysMenu;
import com.epilogue.admin.mapper.SysMenuMapper;
import com.epilogue.admin.service.system.ISysMenuService;
import org.springframework.stereotype.Service;

/**
 * 菜单服务实现
 *
 * @author epilogue
 */
@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements ISysMenuService {
}
