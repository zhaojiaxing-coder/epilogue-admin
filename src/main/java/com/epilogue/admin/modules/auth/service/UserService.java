package com.epilogue.admin.modules.auth.service;

import com.epilogue.admin.common.foundation.TableDataInfo;
import com.epilogue.admin.modules.auth.dto.PasswordRequest;
import com.epilogue.admin.modules.auth.dto.ProfileRequest;
import com.epilogue.admin.modules.auth.dto.RegisterRequest;
import com.epilogue.admin.modules.auth.dto.ForgotPasswordRequest;
import com.epilogue.admin.modules.auth.dto.UserRequest;
import com.epilogue.admin.common.foundation.CommonPageQuery;

/**
 * 用户管理服务接口
 *
 * @author epilogue
 */
public interface UserService {

    TableDataInfo listPage(CommonPageQuery query);

    void add(UserRequest request);

    void edit(Long id, UserRequest request);

    void delete(Long id);

    void resetPassword(Long id);

    String toggleStatus(Long id);

    void updateProfile(ProfileRequest request);

    void changePassword(PasswordRequest request);

    /** 用户自助注册（默认普通用户角色）。 */
    void register(RegisterRequest request);

    /** 基于预留信息（手机号/邮箱）核验身份后重置密码。 */
    void resetPasswordByVerification(ForgotPasswordRequest request);
}
