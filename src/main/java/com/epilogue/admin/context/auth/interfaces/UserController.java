package com.epilogue.admin.context.auth.interfaces;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.epilogue.admin.common.core.domain.AjaxResult;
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
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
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
public class UserController {

    private final AuthApplicationService authApplicationService;
    private final UserRepository userRepository;
    private final UserPOMapper userPOMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/info")
    public AjaxResult getInfo() {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return AjaxResult.error(401, "未登录");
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
        return AjaxResult.success(userInfo);
    }

    @Operation(summary = "用户分页列表")
    @GetMapping("/list")
    public TableDataInfo list(CommonPageQuery query) {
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

    @Operation(summary = "新增用户")
    @PostMapping
    public AjaxResult add(@Valid @RequestBody UserForm form) {
        if (userRepository.existsByUsername(form.getUsername())) {
            return AjaxResult.error("用户名已存在");
        }
        User user = User.create(form.getUsername(), passwordEncoder.encode(form.getPassword()), form.getNickname());
        user.setEmail(form.getEmail());
        user.setPhone(form.getPhone());
        user.setRole(form.getRole());
        userRepository.save(user);
        return AjaxResult.success("新增成功");
    }

    @Operation(summary = "编辑用户")
    @PutMapping("/{id}")
    public AjaxResult edit(@PathVariable Long id, @Valid @RequestBody UserForm form) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return AjaxResult.error("用户不存在");
        }
        user.setNickname(form.getNickname());
        user.setEmail(form.getEmail());
        user.setPhone(form.getPhone());
        user.setRole(form.getRole());
        user.setUpdateTime(LocalDateTime.now());
        userRepository.save(user);
        return AjaxResult.success("修改成功");
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public AjaxResult delete(@PathVariable Long id) {
        User currentUser = userRepository.findById(SecurityUtils.getUserId()).orElse(null);
        if (currentUser != null && currentUser.getId().equals(id)) {
            return AjaxResult.error("不能删除当前登录用户");
        }
        userPOMapper.deleteById(id);
        return AjaxResult.success("删除成功");
    }

    @Operation(summary = "重置密码")
    @PutMapping("/{id}/reset-password")
    public AjaxResult resetPassword(@PathVariable Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return AjaxResult.error("用户不存在");
        }
        user.changePassword(passwordEncoder.encode("123456"));
        userRepository.save(user);
        return AjaxResult.success("密码已重置为 123456");
    }

    @Operation(summary = "切换用户状态")
    @PutMapping("/{id}/status")
    public AjaxResult toggleStatus(@PathVariable Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return AjaxResult.error("用户不存在");
        }
        if (user.isActive()) {
            user.disable();
        } else {
            user.enable();
        }
        userRepository.save(user);
        return AjaxResult.success(user.isActive() ? "已启用" : "已停用");
    }

    @Operation(summary = "修改当前用户个人信息")
    @PutMapping("/profile")
    public AjaxResult updateProfile(@Valid @RequestBody ProfileForm form) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return AjaxResult.error(401, "未登录");
        }
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return AjaxResult.error("用户不存在");
        }
        user.updateProfile(form.getNickname(), form.getEmail(), form.getPhone(), form.getAvatar());
        userRepository.save(user);
        return AjaxResult.success("修改成功");
    }

    @Operation(summary = "修改当前用户密码")
    @PutMapping("/password")
    public AjaxResult changePassword(@Valid @RequestBody PasswordForm form) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return AjaxResult.error(401, "未登录");
        }
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return AjaxResult.error("用户不存在");
        }
        if (!passwordEncoder.matches(form.getOldPassword(), user.getPassword())) {
            return AjaxResult.error("原密码错误");
        }
        user.changePassword(passwordEncoder.encode(form.getNewPassword()));
        userRepository.save(user);
        return AjaxResult.success("密码修改成功");
    }

    @Data
    public static class UserForm {
        @NotBlank(message = "用户名不能为空")
        private String username;
        private String password;
        private String nickname;
        private String email;
        private String phone;
        private String role;
    }

    @Data
    public static class ProfileForm {
        private String nickname;
        private String email;
        private String phone;
        private String avatar;
    }

    @Data
    public static class PasswordForm {
        @NotBlank(message = "原密码不能为空")
        private String oldPassword;
        @NotBlank(message = "新密码不能为空")
        private String newPassword;
    }
}
