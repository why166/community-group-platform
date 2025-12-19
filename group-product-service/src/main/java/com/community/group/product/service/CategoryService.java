package com.community.group.product.service;

import com.community.group.product.vo.CategoryVO;

import java.util.List;

/**
 * 商品分类服务接口
 * 提供商品分类的查询功能
 *
 * @author community-group
 * @since 1.0.0
 */
public interface CategoryService {

    /**
     * 获取分类树形结构
     *
     * @return 分类树
     */
    List<CategoryVO> getTree();

    /**
     * 根据ID获取分类
     *
     * @param id 分类ID
     * @return 分类信息
     */
    CategoryVO getById(Long id);

    /**
     * 获取所有启用的分类
     *
     * @return 分类列表
     */
    List<CategoryVO> listEnabled();
}
