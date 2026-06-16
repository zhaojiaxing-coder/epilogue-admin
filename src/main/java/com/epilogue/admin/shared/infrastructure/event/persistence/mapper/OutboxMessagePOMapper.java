package com.epilogue.admin.shared.infrastructure.event.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.epilogue.admin.shared.infrastructure.event.persistence.OutboxMessagePO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OutboxMessagePOMapper extends BaseMapper<OutboxMessagePO> {}
