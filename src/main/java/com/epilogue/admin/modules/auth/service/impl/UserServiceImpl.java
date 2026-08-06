package com.epilogue.admin.modules.auth.service.impl;

import com.epilogue.admin.modules.auth.service.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.epilogue.admin.common.foundation.Constants;
import com.epilogue.admin.common.foundation.Messages;
import com.epilogue.admin.common.foundation.RoleConstants;
import com.epilogue.admin.common.foundation.TableDataInfo;
import com.epilogue.admin.common.exception.ErrorCode;
import com.epilogue.admin.common.exception.ServiceException;
import com.epilogue.admin.common.util.SecurityUtils;
import com.epilogue.admin.common.foundation.CommonPageQuery;
import com.epilogue.admin.modules.auth.dto.PasswordRequest;
import com.epilogue.admin.modules.auth.dto.ProfileRequest;
import com.epilogue.admin.modules.auth.dto.UserRequest;
import com.epilogue.admin.modules.auth.mapper.UserMapper;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.modules.auth.service.AuthenticationService;
import com.epilogue.admin.modules.auth.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 用户管理服务实现
 *
 * @author epilogue
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final AuthenticationService authenticationService;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public TableDataInfo listPage(CommonPageQuery query) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(User::getCreateTime);

        if (query.getKeyword() != null && !query.getKeyword().isBlank()) {
            wrapper.and(w -> w.like(User::getUsername, query.getKeyword())
                    .or().like(User::getNickname, query.getKeyword())
                    .or().like(User::getEmail, query.getKeyword()));
        }
        if (query.getStatus() != null && !query.getStatus().isBlank()) {
            wrapper.eq(User::getStatus, query.getStatus());
        }

        Page<User> page = new Page<>(query.getPage(), query.getSize());
        Page<User> result = userMapper.selectPage(page, wrapper);
        return new TableDataInfo(result.getTotal(), result.getRecords());
    }

    @Override
    public void add(UserRequest request) {
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new ServiceException(ErrorCode.PARAM_VALIDATION_FAILED, Messages.VALIDATION_FAILED,
                    List.of(Map.of("field", "password", "message", Messages.PASSWORD_REQUIRED)));
        }
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            throw new ServiceException(Messages.USERNAME_EXISTS);
        }
        User user = User.create(request.getUsername(), passwordEncoder.encode(request.getPassword()), request.getNickname());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRole(request.getRole());
        userMapper.insert(user);
    }

    @Override
    public void edit(Long id, UserRequest request) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new ServiceException(ErrorCode.NOT_FOUND, Messages.USER_NOT_FOUND);
        }
        user.setNickname(request.getNickname());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRole(request.getRole());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }

    @Override
    public void delete(Long id) {
        Long currentUserId = SecurityUtils.getUserId();
        if (currentUserId != null && currentUserId.equals(id)) {
            throw new ServiceException(Messages.CANNOT_DELETE_SELF);
        }
        userMapper.deleteById(id);
    }

    @Override
    public void resetPassword(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new ServiceException(ErrorCode.NOT_FOUND, Messages.USER_NOT_FOUND);
        }
        user.changePassword(passwordEncoder.encode(Constants.DEFAULT_PASSWORD));
        userMapper.updateById(user);
    }

    @Override
    public String toggleStatus(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new ServiceException(ErrorCode.NOT_FOUND, Messages.USER_NOT_FOUND);
        }
        if (user.isActive()) {
            user.disable();
        } else {
            user.enable();
        }
        userMapper.updateById(user);
        return user.isActive() ? Messages.ENABLED : Messages.DISABLED;
    }

    @Override
    public void updateProfile(ProfileRequest request) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            throw new ServiceException(ErrorCode.UNAUTHORIZED);
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new ServiceException(ErrorCode.NOT_FOUND, Messages.USER_NOT_FOUND);
        }
        user.updateProfile(request.getNickname(), request.getEmail(), request.getPhone(), request.getAvatar());
        userMapper.updateById(user);
    }

    @Override
    public void changePassword(PasswordRequest request) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            throw new ServiceException(ErrorCode.UNAUTHORIZED);
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new ServiceException(ErrorCode.NOT_FOUND, Messages.USER_NOT_FOUND);
        }
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new ServiceException(Messages.WRONG_OLD_PASSWORD);
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new ServiceException("新密码不能与当前密码相同");
        }
        user.changePassword(passwordEncoder.encode(request.getNewPassword()));
        userMapper.updateById(user);
    }
}
