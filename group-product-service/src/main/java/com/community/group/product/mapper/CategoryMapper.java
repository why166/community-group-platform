package com.community.group.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.group.product.entity.Category;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品分类Mapper接口
 * 提供商品分类数据的CRUD操作
 *
 * @author community-group
 * @since 1.0.0
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
