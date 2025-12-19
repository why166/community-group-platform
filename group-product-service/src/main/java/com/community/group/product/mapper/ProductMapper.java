package com.community.group.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.group.product.entity.Product;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品Mapper接口
 * 提供商品数据的CRUD操作
 *
 * @author community-group
 * @since 1.0.0
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}
