package com.community.group.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.group.product.entity.SeckillProduct;
import org.apache.ibatis.annotations.Mapper;

/**
 * 秒杀商品Mapper接口
 * 提供秒杀商品数据的CRUD操作
 *
 * @author community-group
 * @since 1.0.0
 */
@Mapper
public interface SeckillProductMapper extends BaseMapper<SeckillProduct> {
}
