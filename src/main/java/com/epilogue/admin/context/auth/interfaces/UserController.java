package com.epilogue.admin.context.auth.interfaces;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.epilogue.admin.common.core.domain.ApiResponse;
import com.epilogue.admin.common.exception.ErrorCode;
import com.epilogue.admin.common.exception.ServiceException;
import com.epilogue.admin.common.core.domain.TableDataInfo;
import com.epilogue.admin.common.utils.SecurityUtils;
import com.epilogue.admin.context.auth.application.AuthApplicationService;
import com.epilogue.admin.context.auth.application.query.UserProfileQuery;
import com.epilogue.admin.context.auth.domain.model.User;
import com.epilogue.admin.context.auth.domain.repository.UserRepository;
import com.epilogue.admin.context.auth.infrastructure.persistence.UserPO;
import com.epilogue.admin.context.auth.infrastructure.persistence.mapper.UserPOMapper;
import com.epilogue.admin.context.auth.interfaces.dto.LoginUserVo;
import com.epilogue.admin.context.system.interfaces.dto.CommonPageQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户管理控制器
 *
 * @author epilogue
 */
@Tag(name = "用户管理", description = "用户信息相关接口")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Validated
public class UserController {

    private final AuthApplicationService authApplicationService;
    private final UserRepository userRepository;
    private final UserPOMapper userPOMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/info")
    public ApiResponse getInfo() {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            throw new ServiceException(ErrorCode.UNAUTHORIZED);
        }
        UserProfileQuery profile = authApplicationService.getCurrentUser(userId);
        LoginUserVo.UserInfoVo userInfo = LoginUserVo.UserInfoVo.builder()
                .id(profile.getId())
                .username(profile.getUsername())
                .nickname(profile.getNickname())
                .avatar(profile.getAvatar())
                .email(profile.getEmail())
                .phone(profile.getPhone())
                .role(profile.getRole())
                .createTime(profile.getCreateTime())
                .build();
        return ApiResponse.success(userInfo);
    }

    @Operation(summary = "用户分页列表")
    @GetMapping("/list")
    public ApiResponse list(@Valid CommonPageQuery query) {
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
        return ApiResponse.success(new TableDataInfo(result.getTotal(), result.getRecords()));
    }

    @Operation(summary = "新增用户")
    @PostMapping
    public ApiResponse add(@Valid @RequestBody UserForm form) {
        if (form.getPassword() == null || form.getPassword().isBlank()) {
            throw new ServiceException(ErrorCode.PARAM_VALIDATION_FAILED, "参数校验失败",
                    List.of(java.util.Map.of("field", "password", "message", "密码不能为空")));
        }
        if (userRepository.existsByUsername(form.getUsername())) {
            throw new ServiceException("用户名已存在");
        }
        User user = User.create(form.getUsername(), passwordEncoder.encode(form.getPassword()), form.getNickname());
        user.setEmail(form.getEmail());
        user.setPhone(form.getPhone());
        user.setRole(form.getRole());
        userRepository.save(user);
        return ApiResponse.success("新增成功");
    }

    @Operation(summary = "编辑用户")
    @PutMapping("/{id}")
    public ApiResponse edit(@PathVariable Long id, @Valid @RequestBody UserForm form) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            throw new ServiceException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        user.setNickname(form.getNickname());
        user.setEmail(form.getEmail());
        user.setPhone(form.getPhone());
        user.setRole(form.getRole());
        user.setUpdateTime(LocalDateTime.now());
        userRepository.save(user);
        return ApiResponse.success("修改成功");
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public ApiResponse delete(@PathVariable Long id) {
        User currentUser = userRepository.findById(SecurityUtils.getUserId()).orElse(null);
        if (currentUser != null && currentUser.getId().equals(id)) {
            throw new ServiceException("不能删除当前登录用户");
        }
        userPOMapper.deleteById(id);
        return ApiResponse.success("删除成功");
    }

    @Operation(summary = "重置密码")
    @PutMapping("/{id}/reset-password")
    public ApiResponse resetPassword(@PathVariable Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            throw new ServiceException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        user.changePassword(passwordEncoder.encode("123456"));
        userRepository.save(user);
        return ApiResponse.success("密码已重置为 123456");
    }

    @Operation(summary = "切换用户状态")
    @PutMapping("/{id}/status")
    public ApiResponse toggleStatus(@PathVariable Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            throw new ServiceException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        if (user.isActive()) {
            user.disable();
        } else {
            user.enable();
        }
        userRepository.save(user);
        return ApiResponse.success(user.isActive() ? "已启用" : "已停用");
    }

    @Operation(summary = "修改当前用户个人信息")
    @PutMapping("/profile")
    public ApiResponse updateProfile(@Valid @RequestBody ProfileForm form) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            throw new ServiceException(ErrorCode.UNAUTHORIZED);
        }
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new ServiceException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        user.updateProfile(form.getNickname(), form.getEmail(), form.getPhone(), form.getAvatar());
        userRepository.save(user);
        return ApiResponse.success("修改成功");
    }

    @Operation(summary = "修改当前用户密码")
    @PutMapping("/password")
    public ApiResponse changePassword(@Valid @RequestBody PasswordForm form) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            throw new ServiceException(ErrorCode.UNAUTHORIZED);
        }
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new ServiceException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        if (!passwordEncoder.matches(form.getOldPassword(), user.getPassword())) {
            throw new ServiceException("原密码错误");
        }
        user.changePassword(passwordEncoder.encode(form.getNewPassword()));
        userRepository.save(user);
        return ApiResponse.success("密码修改成功");
    }

    @Data
    @Schema(description = "用户新增/编辑表单")
    public static class UserForm {
        @Schema(description = "用户名", example = "zhangsan")
        @NotBlank(message = "用户名不能为空")
        @Size(max = 50, message = "用户名长度不能超过 50 个字符")
        @Pattern(regexp = "^[A-Za-z0-9_]+$", message = "用户名只能包含字母、数字和下划线")
        private String username;

        @Schema(description = "密码。新增用户时必填，编辑用户时可为空", example = "123456")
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

        @Schema(description = "角色", example = "普通用户")
        @Size(max = 50, message = "角色长度不能超过 50 个字符")
        private String role;
    }

    @Data
    @Schema(description = "个人资料表单")
    public static class ProfileForm {
        @Schema(description = "昵称", example = "系统管理员")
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
