package com.community.group.groupbuy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.group.groupbuy.entity.GroupBuy;
import org.apache.ibatis.annotations.Mapper;

/**
 * 拼团Mapper接口
 * 提供拼团数据的CRUD操作
 *
 * @author community-group
 * @since 1.0.0
 */
@Mapper
public interface GroupBuyMapper extends BaseMapper<GroupBuy> {
}
