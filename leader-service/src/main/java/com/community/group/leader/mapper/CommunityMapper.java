package com.community.group.leader.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.group.leader.entity.Community;
import org.apache.ibatis.annotations.Mapper;

/**
 * 社区Mapper接口
 * 提供社区数据的CRUD操作
 *
 * @author community-group
 * @since 1.0.0
 */
@Mapper
public interface CommunityMapper extends BaseMapper<Community> {
}
