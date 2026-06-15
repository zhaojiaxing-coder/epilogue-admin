package com.epilogue.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.epilogue.admin.entity.TableData;
import org.apache.ibatis.annotations.Mapper;

/**
 * 业务数据 Mapper，继承 MyBatis-Plus BaseMapper 获得内置 CRUD 能力
 *
 * @author epilogue
 */
@Mapper
public interface TableDataMapper extends BaseMapper<TableData> {
}
