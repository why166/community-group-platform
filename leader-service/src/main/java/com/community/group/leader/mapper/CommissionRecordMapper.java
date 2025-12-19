package com.community.group.leader.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.group.leader.entity.CommissionRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 佣金记录Mapper接口
 * 提供佣金记录数据的CRUD操作
 *
 * @author community-group
 * @since 1.0.0
 */
@Mapper
public interface CommissionRecordMapper extends BaseMapper<CommissionRecord> {
}
