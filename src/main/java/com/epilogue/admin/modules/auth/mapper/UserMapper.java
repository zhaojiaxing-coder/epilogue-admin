package com.epilogue.admin.modules.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.epilogue.admin.modules.auth.model.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户 Mapper
 *
 * @author epilogue
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 统计包含已逻辑删除记录在内的同名用户数。
     *
     * <p>sys_user.username 上有唯一索引，逻辑删除只是把 del_flag 置 2、行仍留在表里；
     * 而 MyBatis-Plus 的 selectCount 会自动拼上 {@code del_flag = '0'}，
     * 看不到这些历史行，于是"用户名已存在"校验能通过，insert 时撞唯一索引抛 500。
     * 手写 SQL 绕开逻辑删除改写，让校验口径与数据库约束一致。</p>
     *
     * @param username 用户名
     * @return 同名行数（含已删除）
     */
    @Select("SELECT COUNT(1) FROM sys_user WHERE username = #{username}")
    long countByUsernameIncludingDeleted(@Param("username") String username);
}
