package com.community.group.groupbuy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.group.groupbuy.entity.GroupMember;
import org.apache.ibatis.annotations.Mapper;

/**
 * 拼团成员Mapper接口
 * 提供拼团成员数据的CRUD操作
 *
 * @author community-group
 * @since 1.0.0
 */
@Mapper
public interface GroupMemberMapper extends BaseMapper<GroupMember> {
}
