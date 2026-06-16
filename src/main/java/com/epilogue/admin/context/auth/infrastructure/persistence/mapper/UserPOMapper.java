package com.epilogue.admin.context.auth.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.epilogue.admin.context.auth.infrastructure.persistence.UserPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 PO Mapper — 仅用于基础设施层
 *
 * @author epilogue
 */
@Mapper
public interface UserPOMapper extends BaseMapper<UserPO> {
}
