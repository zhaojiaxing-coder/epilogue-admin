package com.epilogue.admin.modules.auth.service;

import com.epilogue.admin.common.foundation.TableDataInfo;
import com.epilogue.admin.modules.auth.dto.PasswordRequest;
import com.epilogue.admin.modules.auth.dto.ProfileRequest;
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
}
