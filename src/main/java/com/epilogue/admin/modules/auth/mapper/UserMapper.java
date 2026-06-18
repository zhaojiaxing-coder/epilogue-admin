package com.epilogue.admin.modules.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.epilogue.admin.modules.auth.model.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper
 *
 * @author epilogue
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
