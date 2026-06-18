package com.epilogue.admin.context.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.epilogue.admin.common.constant.Constants;
import com.epilogue.admin.common.constant.Messages;
import com.epilogue.admin.common.constant.RoleConstants;
import com.epilogue.admin.common.core.domain.TableDataInfo;
import com.epilogue.admin.common.exception.ErrorCode;
import com.epilogue.admin.common.exception.ServiceException;
import com.epilogue.admin.common.utils.SecurityUtils;
import com.epilogue.admin.context.auth.domain.model.User;
import com.epilogue.admin.context.auth.domain.repository.UserRepository;
import com.epilogue.admin.context.auth.infrastructure.persistence.UserPO;
import com.epilogue.admin.context.auth.infrastructure.persistence.mapper.UserPOMapper;
import com.epilogue.admin.context.system.interfaces.dto.CommonPageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 用户管理服务
 *
 * @author epilogue
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserPOMapper userPOMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public TableDataInfo listPage(CommonPageQuery query) {
        LambdaQueryWrapper<UserPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(UserPO::getCreateTime);

        if (query.getKeyword() != null && !query.getKeyword().isBlank()) {
            wrapper.and(w -> w.like(UserPO::getUsername, query.getKeyword())
                    .or().like(UserPO::getNickname, query.getKeyword())
                    .or().like(UserPO::getEmail, query.getKeyword()));
        }
        if (query.getStatus() != null && !query.getStatus().isBlank()) {
            wrapper.eq(UserPO::getStatus, query.getStatus());
        }

        Page<UserPO> page = new Page<>(query.getPage(), query.getSize());
        Page<UserPO> result = userPOMapper.selectPage(page, wrapper);
        return new TableDataInfo(result.getTotal(), result.getRecords());
    }

    public void add(UserForm form) {
        if (form.getPassword() == null || form.getPassword().isBlank()) {
            throw new ServiceException(ErrorCode.PARAM_VALIDATION_FAILED, Messages.VALIDATION_FAILED,
                    List.of(Map.of("field", "password", "message", Messages.PASSWORD_REQUIRED)));
        }
        if (userRepository.existsByUsername(form.getUsername())) {
            throw new ServiceException(Messages.USERNAME_EXISTS);
        }
        User user = User.create(form.getUsername(), passwordEncoder.encode(form.getPassword()), form.getNickname());
        user.setEmail(form.getEmail());
        user.setPhone(form.getPhone());
        user.setRole(form.getRole());
        userRepository.save(user);
    }

    public void edit(Long id, UserForm form) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            throw new ServiceException(ErrorCode.NOT_FOUND, Messages.USER_NOT_FOUND);
        }
        user.setNickname(form.getNickname());
        user.setEmail(form.getEmail());
        user.setPhone(form.getPhone());
        user.setRole(form.getRole());
        user.setUpdateTime(LocalDateTime.now());
        userRepository.save(user);
    }

    public void delete(Long id) {
        User currentUser = userRepository.findById(SecurityUtils.getUserId()).orElse(null);
        if (currentUser != null && currentUser.getId().equals(id)) {
            throw new ServiceException(Messages.CANNOT_DELETE_SELF);
        }
        userPOMapper.deleteById(id);
    }

    public void resetPassword(Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            throw new ServiceException(ErrorCode.NOT_FOUND, Messages.USER_NOT_FOUND);
        }
        user.changePassword(passwordEncoder.encode(Constants.DEFAULT_PASSWORD));
        userRepository.save(user);
    }

    public String toggleStatus(Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            throw new ServiceException(ErrorCode.NOT_FOUND, Messages.USER_NOT_FOUND);
        }
        if (user.isActive()) {
            user.disable();
        } else {
            user.enable();
        }
        userRepository.save(user);
        return user.isActive() ? Messages.ENABLED : Messages.DISABLED;
    }

    public void updateProfile(ProfileForm form) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            throw new ServiceException(ErrorCode.UNAUTHORIZED);
        }
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new ServiceException(ErrorCode.NOT_FOUND, Messages.USER_NOT_FOUND);
        }
        user.updateProfile(form.getNickname(), form.getEmail(), form.getPhone(), form.getAvatar());
        userRepository.save(user);
    }

    public void changePassword(PasswordForm form) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            throw new ServiceException(ErrorCode.UNAUTHORIZED);
        }
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new ServiceException(ErrorCode.NOT_FOUND, Messages.USER_NOT_FOUND);
        }
        if (!passwordEncoder.matches(form.getOldPassword(), user.getPassword())) {
            throw new ServiceException(Messages.WRONG_OLD_PASSWORD);
        }
        user.changePassword(passwordEncoder.encode(form.getNewPassword()));
        userRepository.save(user);
    }

    // ---- 表单 DTO ----

    @Data
    @Schema(description = "用户新增/编辑表单")
    public static class UserForm {
        @Schema(description = "用户名", example = "zhangsan")
        @NotBlank(message = "用户名不能为空")
        @Size(max = 50, message = "用户名长度不能超过 50 个字符")
        @Pattern(regexp = "^[A-Za-z0-9_]+$", message = "用户名只能包含字母、数字和下划线")
        private String username;

        @Schema(description = "密码。新增用户时必填，编辑用户时可为空", example = Constants.DEFAULT_PASSWORD)
        @Pattern(regexp = "^$|^.{6,100}$", message = "密码长度必须在 6 到 100 个字符之间")
        private String password;

        @Schema(description = "昵称", example = "张三")
        @Size(max = 50, message = "昵称长度不能超过 50 个字符")
        private String nickname;

        @Schema(description = "邮箱", example = "zhangsan@example.com")
        @Email(message = "邮箱格式不正确")
        @Size(max = 100, message = "邮箱长度不能超过 100 个字符")
        private String email;

        @Schema(description = "手机号", example = "13800000000")
        @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
        private String phone;

        @Schema(description = "角色", example = RoleConstants.NORMAL_USER)
        @Size(max = 50, message = "角色长度不能超过 50 个字符")
        private String role;
    }

    @Data
    @Schema(description = "个人资料表单")
    public static class ProfileForm {
        @Schema(description = "昵称", example = RoleConstants.SYSTEM_ADMIN)
        @Size(max = 50, message = "昵称长度不能超过 50 个字符")
        private String nickname;

        @Schema(description = "邮箱", example = "admin@example.com")
        @Email(message = "邮箱格式不正确")
        @Size(max = 100, message = "邮箱长度不能超过 100 个字符")
        private String email;

        @Schema(description = "手机号", example = "13800000000")
        @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
        private String phone;

        @Schema(description = "头像地址")
        @Size(max = 500, message = "头像地址长度不能超过 500 个字符")
        private String avatar;
    }

    @Data
    @Schema(description = "修改密码表单")
    public static class PasswordForm {
        @Schema(description = "原密码")
        @NotBlank(message = "原密码不能为空")
        @Size(min = 6, max = 100, message = "原密码长度必须在 6 到 100 个字符之间")
        private String oldPassword;

        @Schema(description = "新密码")
        @NotBlank(message = "新密码不能为空")
        @Size(min = 6, max = 100, message = "新密码长度必须在 6 到 100 个字符之间")
        private String newPassword;
    }
}
