package com.community.group.leader.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.group.leader.entity.Leader;
import org.apache.ibatis.annotations.Mapper;

/**
 * 团长Mapper接口
 * 提供团长数据的CRUD操作
 *
 * @author community-group
 * @since 1.0.0
 */
@Mapper
public interface LeaderMapper extends BaseMapper<Leader> {
}
