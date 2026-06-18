package com.epilogue.admin.modules.auth.service;

import com.epilogue.admin.common.core.TableDataInfo;
import com.epilogue.admin.modules.auth.dto.PasswordForm;
import com.epilogue.admin.modules.auth.dto.ProfileForm;
import com.epilogue.admin.modules.auth.dto.UserForm;
import com.epilogue.admin.common.dto.CommonPageQuery;

/**
 * 用户管理服务接口
 *
 * @author epilogue
 */
public interface UserService {

    TableDataInfo listPage(CommonPageQuery query);

    void add(UserForm form);

    void edit(Long id, UserForm form);

    void delete(Long id);

    void resetPassword(Long id);

    String toggleStatus(Long id);

    void updateProfile(ProfileForm form);

    void changePassword(PasswordForm form);
}
