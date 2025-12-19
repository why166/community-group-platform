package com.community.group.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.community.group.common.exception.BusinessException;
import com.community.group.product.entity.Category;
import com.community.group.product.mapper.CategoryMapper;
import com.community.group.product.service.CategoryService;
import com.community.group.product.vo.CategoryVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商品分类服务实现类
 * 实现商品分类的查询功能
 *
 * @author community-group
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    /**
     * 获取分类树形结构
     *
     * @return 分类树
     */
    @Override
    public List<CategoryVO> getTree() {
        // 查询所有启用的分类
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getStatus, 1)
               .orderByAsc(Category::getSortOrder);
        List<Category> allCategories = categoryMapper.selectList(wrapper);
        
        // 转换为VO
        List<CategoryVO> voList = allCategories.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        // 构建树形结构
        return buildTree(voList);
    }

    /**
     * 根据ID获取分类
     *
     * @param id 分类ID
     * @return 分类信息
     */
    @Override
    public CategoryVO getById(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        return convertToVO(category);
    }

    /**
     * 获取所有启用的分类
     *
     * @return 分类列表
     */
    @Override
    public List<CategoryVO> listEnabled() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getStatus, 1)
               .orderByAsc(Category::getSortOrder);
        List<Category> list = categoryMapper.selectList(wrapper);
        return list.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    /**
     * 构建树形结构
     *
     * @param voList 分类VO列表
     * @return 树形结构
     */
    private List<CategoryVO> buildTree(List<CategoryVO> voList) {
        // 按父ID分组
        Map<Long, List<CategoryVO>> parentMap = voList.stream()
                .collect(Collectors.groupingBy(CategoryVO::getParentId));
        
        // 设置子分类
        voList.forEach(vo -> vo.setChildren(parentMap.getOrDefault(vo.getId(), new ArrayList<>())));
        
        // 返回顶级分类
        return voList.stream()
                .filter(vo -> vo.getParentId() == null || vo.getParentId() == 0)
                .collect(Collectors.toList());
    }

    /**
     * 将实体转换为VO
     *
     * @param category 分类实体
     * @return 分类VO
     */
    private CategoryVO convertToVO(Category category) {
        CategoryVO vo = new CategoryVO();
        BeanUtils.copyProperties(category, vo);
        return vo;
    }
}
