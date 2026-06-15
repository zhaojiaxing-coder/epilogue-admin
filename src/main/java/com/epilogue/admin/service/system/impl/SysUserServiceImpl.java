package com.epilogue.admin.service.system.impl;

import cn.hutool.crypto.SecureUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.epilogue.admin.common.constant.UserConstants;
import com.epilogue.admin.entity.SysUser;
import com.epilogue.admin.mapper.SysUserMapper;
import com.epilogue.admin.service.system.ISysUserService;
import org.springframework.stereotype.Service;

/**
 * 系统用户服务实现
 *
 * @author epilogue
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements ISysUserService {

    /**
     * 用户登录认证：校验用户名、密码和账号状态
     */
    @Override
    public SysUser login(String username, String password) {
        SysUser user = getByUsername(username);
        if (user == null) {
            return null;
        }
        // 检查账号状态
        if (UserConstants.USER_STATUS_DISABLED.equals(user.getStatus())) {
            return null;
        }
        // 校验密码（MD5 加密后比对，与若依风格一致）
        String encryptedPassword = SecureUtil.md5(password);
        if (!encryptedPassword.equals(user.getPassword())) {
            return null;
        }
        return user;
    }

    /**
     * 根据用户名查询用户
     */
    @Override
    public SysUser getByUsername(String username) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        return this.getOne(wrapper);
    }
}
