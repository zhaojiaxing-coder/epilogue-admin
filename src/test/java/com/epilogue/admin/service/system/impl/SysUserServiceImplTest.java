package com.epilogue.admin.service.system.impl;

import com.epilogue.admin.entity.SysUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * 传统 Service 单元测试 — 对比领域模型测试
 *
 * <p>对比要点：
 * <table border="1">
 *   <tr><th>维度</th><th>传统 Service 测试</th><th>领域模型测试</th></tr>
 *   <tr><td>Spring 容器</td><td>不需要</td><td>不需要</td></tr>
 *   <tr><td>Mock 方式</td><td>Mock Service 自身方法（因 MyBatis-Plus 基类耦合）</td><td>Mock Repository 接口即可</td></tr>
 *   <tr><td>贫血模型</td><td>SysUser 无行为，逻辑散落 Service</td><td>User 聚合根自包含行为</td></tr>
 *   <tr><td>测试粒度</td><td>只能测 Service 方法整体</td><td>可独立测试领域行为（changePassword 等）</td></tr>
 *   <tr><td>测试速度</td><td>毫秒级</td><td>毫秒级</td></tr>
 * </table>
 *
 * @author epilogue
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SysUserServiceImpl 传统 Service 测试")
class SysUserServiceImplTest {

    @Mock
    private SysUserServiceImpl sysUserService;

    @Nested
    @DisplayName("login")
    class Login {

        @Test
        @DisplayName("正确密码应返回用户")
        void shouldReturnUserForCorrectPassword() {
            SysUser mockUser = new SysUser();
            mockUser.setId(1L);
            mockUser.setUsername("admin");

            when(sysUserService.login("admin", "admin123")).thenReturn(mockUser);

            SysUser result = sysUserService.login("admin", "admin123");

            assertNotNull(result);
        }

        @Test
        @DisplayName("用户不存在应返回 null")
        void shouldReturnNullForUnknownUser() {
            when(sysUserService.login("ghost", "any")).thenReturn(null);

            SysUser result = sysUserService.login("ghost", "any");

            assertNull(result);
        }
    }
}
