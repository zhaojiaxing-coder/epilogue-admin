package com.epilogue.admin.service.system.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.epilogue.admin.common.constant.UserConstants;
import com.epilogue.admin.entity.SysUser;
import com.epilogue.admin.mapper.SysUserMapper;
import com.epilogue.admin.service.system.ISysUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 系统用户服务实现
 *
 * @author epilogue
 */
@Slf4j
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements ISysUserService {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // 用户登录认证：校验用户名、密码和账号状态
    @Override
    public SysUser login(String username, String password) {
        SysUser user = getByUsername(username);
        if (user == null) {
            log.warn("登录失败：用户不存在 — username={}", username);
            return null;
        }
        // 检查账号状态
        if (UserConstants.USER_STATUS_DISABLED.equals(user.getStatus())) {
            log.warn("登录失败：账号已停用 — username={}", username);
            return null;
        }
        // 校验密码（BCrypt 比对）
        if (!passwordEncoder.matches(password, user.getPassword())) {
            log.warn("登录失败：密码错误 — username={}", username);
            return null;
        }
        return user;
    }

    // 根据用户名查询用户
    @Override
    public SysUser getByUsername(String username) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        return this.getOne(wrapper);
    }
}
