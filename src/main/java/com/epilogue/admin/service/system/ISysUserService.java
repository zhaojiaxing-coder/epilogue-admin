package com.epilogue.admin.service.system;

import com.baomidou.mybatisplus.extension.service.IService;
import com.epilogue.admin.entity.SysUser;

/**
 * 系统用户服务接口
 *
 * @author epilogue
 */
public interface ISysUserService extends IService<SysUser> {

    /**
     * 用户登录认证
     *
     * @param username 用户名
     * @param password 密码（明文）
     * @return 认证成功返回用户对象，失败返回 null
     */
    SysUser login(String username, String password);

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户对象
     */
    SysUser getByUsername(String username);
}
