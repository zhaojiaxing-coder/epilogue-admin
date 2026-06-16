package com.epilogue.admin.context.system.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.epilogue.admin.context.system.infrastructure.persistence.OperationLogPO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OperationLogPOMapper extends BaseMapper<OperationLogPO> {}
