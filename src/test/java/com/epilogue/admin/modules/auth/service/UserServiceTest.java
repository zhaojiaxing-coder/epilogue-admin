package com.epilogue.admin.modules.auth.service;

import com.epilogue.admin.modules.auth.service.impl.UserServiceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.epilogue.admin.common.foundation.CommonPageQuery;
import com.epilogue.admin.common.foundation.Messages;
import com.epilogue.admin.common.foundation.TableDataInfo;
import com.epilogue.admin.common.security.AuthenticationContextHolder;
import com.epilogue.admin.common.security.TokenService;
import com.epilogue.admin.modules.auth.dto.PasswordRequest;
import com.epilogue.admin.modules.auth.dto.ProfileRequest;
import com.epilogue.admin.modules.auth.dto.UserRequest;
import com.epilogue.admin.modules.auth.mapper.UserMapper;
import com.epilogue.admin.modules.auth.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 用户管理服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private AuthenticationService authenticationService;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        User loginUser = createTestUser();
        AuthenticationContextHolder.setContext(loginUser);
    }

    @AfterEach
    void tearDown() {
        AuthenticationContextHolder.clearContext();
    }

    @Test
    @DisplayName("分页查询用户列表 - 成功")
    void listPage_success() {
        // given
        CommonPageQuery query = new CommonPageQuery();
        query.setPage(1);
        query.setSize(10);

        User user = createTestUser();
        Page<User> pageResult = new Page<>();
        pageResult.setTotal(1);
        pageResult.setRecords(Collections.singletonList(user));

        when(userMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(pageResult);

        // when
        TableDataInfo result = userService.listPage(query);

        // then
        assertNotNull(result);
        assertEquals(1L, result.getTotal());
        assertEquals(1, result.getRows().size());
    }

    @Test
    @DisplayName("新增用户 - 成功")
    void add_success() {
        // given
        UserRequest request = new UserRequest();
        request.setUsername("newuser");
        request.setPassword("123456");
        request.setNickname("新用户");
        request.setEmail("new@example.com");
        request.setPhone("13800138001");
        request.setRole("普通用户");

        when(userMapper.countByUsernameIncludingDeleted("newuser")).thenReturn(0L);
        when(passwordEncoder.encode("123456")).thenReturn("encoded-password");
        when(userMapper.insert(any(User.class))).thenReturn(1);

        // when
        assertDoesNotThrow(() -> userService.add(request));

        // then
        verify(userMapper).insert(any(User.class));
    }

    @Test
    @DisplayName("新增用户 - 用户名已存在")
    void add_usernameExists() {
        // given
        UserRequest request = new UserRequest();
        request.setUsername("admin");
        request.setPassword("123456");

        when(userMapper.countByUsernameIncludingDeleted("admin")).thenReturn(1L);

        // when & then
        Exception exception = assertThrows(Exception.class, () -> userService.add(request));
        assertTrue(exception.getMessage().contains(Messages.USERNAME_EXISTS));
    }

    @Test
    @DisplayName("编辑用户 - 成功")
    void edit_success() {
        // given
        Long id = 2L;
        UserRequest request = new UserRequest();
        request.setUsername("testuser");
        request.setNickname("更新昵称");
        request.setEmail("update@example.com");

        User existingUser = createTestUser();
        existingUser.setId(id);
        existingUser.setUsername("testuser");

        when(userMapper.selectById(id)).thenReturn(existingUser);
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        // when
        assertDoesNotThrow(() -> userService.edit(id, request));

        // then
        verify(userMapper).updateById(any(User.class));
    }

    @Test
    @DisplayName("删除用户 - 成功")
    void delete_success() {
        // given
        Long id = 2L;
        when(userMapper.deleteById(id)).thenReturn(1);

        // when
        assertDoesNotThrow(() -> userService.delete(id));

        // then
        verify(userMapper).deleteById(id);
    }

    @Test
    @DisplayName("重置密码 - 成功")
    void resetPassword_success() {
        // given
        Long id = 2L;
        User user = createTestUser();
        user.setId(id);

        when(userMapper.selectById(id)).thenReturn(user);
        when(passwordEncoder.encode(anyString())).thenReturn("new-encoded-password");
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        // when
        assertDoesNotThrow(() -> userService.resetPassword(id));

        // then
        verify(userMapper).updateById(any(User.class));
    }

    @Test
    @DisplayName("切换用户状态 - 从正常到停用")
    void toggleStatus_disable() {
        // given
        Long id = 2L;
        User user = createTestUser();
        user.setId(id);
        user.setStatus("0"); // 正常状态

        when(userMapper.selectById(id)).thenReturn(user);
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        // when
        String result = userService.toggleStatus(id);

        // then
        assertEquals(Messages.DISABLED, result);
    }

    @Test
    @DisplayName("切换用户状态 - 从停用到正常")
    void toggleStatus_enable() {
        // given
        Long id = 2L;
        User user = createTestUser();
        user.setId(id);
        user.setStatus("1"); // 停用状态

        when(userMapper.selectById(id)).thenReturn(user);
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        // when
        String result = userService.toggleStatus(id);

        // then
        assertEquals(Messages.ENABLED, result);
    }

    @Test
    @DisplayName("修改个人资料 - 成功")
    void updateProfile_success() {
        // given
        ProfileRequest request = new ProfileRequest();
        request.setNickname("新昵称");
        request.setEmail("new@example.com");
        request.setPhone("13900139000");

        User user = createTestUser();
        when(userMapper.selectById(1L)).thenReturn(user);
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        // when
        assertDoesNotThrow(() -> userService.updateProfile(request));

        // then
        verify(userMapper).updateById(any(User.class));
    }

    @Test
    @DisplayName("修改密码 - 成功")
    void changePassword_success() {
        // given
        PasswordRequest request = new PasswordRequest();
        request.setOldPassword("old123");
        request.setNewPassword("new123");

        User user = createTestUser();
        user.setPassword("encoded-old-password");

        when(userMapper.selectById(1L)).thenReturn(user);
        when(passwordEncoder.matches("old123", "encoded-old-password")).thenReturn(true);
        when(passwordEncoder.encode("new123")).thenReturn("encoded-new-password");
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        // when
        assertDoesNotThrow(() -> userService.changePassword(request));

        // then
        verify(userMapper).updateById(any(User.class));
    }

    @Test
    @DisplayName("修改密码 - 原密码错误")
    void changePassword_wrongOldPassword() {
        // given
        PasswordRequest request = new PasswordRequest();
        request.setOldPassword("wrong-old");
        request.setNewPassword("new123");

        User user = createTestUser();
        user.setPassword("encoded-old-password");

        when(userMapper.selectById(1L)).thenReturn(user);
        when(passwordEncoder.matches("wrong-old", "encoded-old-password")).thenReturn(false);

        // when & then
        Exception exception = assertThrows(Exception.class, () -> userService.changePassword(request));
        assertTrue(exception.getMessage().contains(Messages.WRONG_OLD_PASSWORD));
    }

    private User createTestUser() {
        User user = User.create("admin", "encoded-password", "管理员");
        user.setId(1L);
        user.setEmail("admin@example.com");
        user.setPhone("13800138000");
        user.setRole("系统管理员");
        return user;
    }
}
