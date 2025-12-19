package com.community.group.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.group.common.constant.RedisConstant;
import com.community.group.common.exception.BusinessException;
import com.community.group.common.result.PageResult;
import com.community.group.common.result.ResultCode;
import com.community.group.common.util.RedisUtil;
import com.community.group.product.dto.ProductDTO;
import com.community.group.product.dto.ProductQueryDTO;
import com.community.group.product.entity.Category;
import com.community.group.product.entity.Product;
import com.community.group.product.mapper.CategoryMapper;
import com.community.group.product.mapper.ProductMapper;
import com.community.group.product.service.ProductService;
import com.community.group.product.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品服务实现类
 * 实现商品的增删改查功能，包含Redis库存预热
 *
 * @author community-group
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;
    private final RedisUtil redisUtil;

    /**
     * 创建商品
     *
     * @param dto 商品参数
     * @return 商品ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(ProductDTO dto) {
        log.info("创建商品: name={}", dto.getName());
        
        Product product = new Product();
        BeanUtils.copyProperties(dto, product);
        product.setAvailableStock(dto.getTotalStock());
        product.setLockedStock(0);
        product.setSalesCount(0);
        product.setIsSeckill(0);
        product.setStatus(0); // 默认下架
        
        productMapper.insert(product);
        log.info("创建商品成功: productId={}", product.getId());
        
        return product.getId();
    }

    /**
     * 更新商品
     *
     * @param dto 商品参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ProductDTO dto) {
        log.info("更新商品: id={}", dto.getId());
        
        Product product = productMapper.selectById(dto.getId());
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        
        BeanUtils.copyProperties(dto, product);
        productMapper.updateById(product);
        
        // 清除缓存
        redisUtil.delete(RedisConstant.PRODUCT_INFO_PREFIX + dto.getId());
        
        log.info("更新商品成功: productId={}", dto.getId());
    }

    /**
     * 根据ID获取商品信息
     *
     * @param id 商品ID
     * @return 商品信息
     */
    @Override
    public ProductVO getById(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        return convertToVO(product);
    }

    /**
     * 分页查询商品列表
     *
     * @param dto 查询参数
     * @return 分页结果
     */
    @Override
    public PageResult<ProductVO> page(ProductQueryDTO dto) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(dto.getName()), Product::getName, dto.getName())
               .eq(dto.getCategoryId() != null, Product::getCategoryId, dto.getCategoryId())
               .eq(dto.getStatus() != null, Product::getStatus, dto.getStatus())
               .eq(dto.getIsSeckill() != null, Product::getIsSeckill, dto.getIsSeckill())
               .eq(dto.getGroupSize() != null, Product::getGroupSize, dto.getGroupSize())
               .ge(dto.getMinPrice() != null, Product::getGroupPrice, dto.getMinPrice())
               .le(dto.getMaxPrice() != null, Product::getGroupPrice, dto.getMaxPrice())
               .orderByAsc(Product::getSortOrder)
               .orderByDesc(Product::getCreateTime);
        
        Page<Product> page = new Page<>(dto.getCurrent(), dto.getSize());
        Page<Product> result = productMapper.selectPage(page, wrapper);
        
        List<ProductVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(result.getCurrent(), result.getSize(), result.getTotal(), voList);
    }

    /**
     * 获取热门商品列表
     *
     * @param limit 数量限制
     * @return 商品列表
     */
    @Override
    public List<ProductVO> listHot(Integer limit) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1)
               .orderByDesc(Product::getSalesCount)
               .last("LIMIT " + limit);
        
        List<Product> list = productMapper.selectList(wrapper);
        return list.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    /**
     * 商品上架
     *
     * @param id 商品ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onShelf(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        product.setStatus(1);
        productMapper.updateById(product);
        
        // 预热库存到Redis
        warmUpStock(id);
        
        log.info("商品上架成功: productId={}", id);
    }

    /**
     * 商品下架
     *
     * @param id 商品ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void offShelf(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        product.setStatus(0);
        productMapper.updateById(product);
        
        // 清除Redis缓存
        redisUtil.delete(RedisConstant.PRODUCT_STOCK_PREFIX + id);
        redisUtil.delete(RedisConstant.PRODUCT_INFO_PREFIX + id);
        
        log.info("商品下架成功: productId={}", id);
    }

    /**
     * 删除商品
     *
     * @param id 商品ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        productMapper.deleteById(id);
        
        // 清除Redis缓存
        redisUtil.delete(RedisConstant.PRODUCT_STOCK_PREFIX + id);
        redisUtil.delete(RedisConstant.PRODUCT_INFO_PREFIX + id);
        
        log.info("删除商品成功: productId={}", id);
    }

    /**
     * 扣减库存
     * 先从Redis扣减，再更新数据库
     *
     * @param productId 商品ID
     * @param quantity  数量
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deductStock(Long productId, Integer quantity) {
        String stockKey = RedisConstant.PRODUCT_STOCK_PREFIX + productId;
        
        // 从Redis扣减库存
        Long remainStock = redisUtil.decrement(stockKey, quantity);
        if (remainStock < 0) {
            // 库存不足，恢复Redis库存
            redisUtil.increment(stockKey, quantity);
            log.warn("商品库存不足: productId={}, quantity={}", productId, quantity);
            return false;
        }
        
        // 更新数据库库存
        Product product = productMapper.selectById(productId);
        if (product == null || product.getAvailableStock() < quantity) {
            // 数据库库存不足，恢复Redis库存
            redisUtil.increment(stockKey, quantity);
            log.warn("商品数据库库存不足: productId={}", productId);
            return false;
        }
        
        product.setAvailableStock(product.getAvailableStock() - quantity);
        product.setLockedStock(product.getLockedStock() + quantity);
        productMapper.updateById(product);
        
        log.info("扣减库存成功: productId={}, quantity={}", productId, quantity);
        return true;
    }

    /**
     * 恢复库存
     *
     * @param productId 商品ID
     * @param quantity  数量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreStock(Long productId, Integer quantity) {
        String stockKey = RedisConstant.PRODUCT_STOCK_PREFIX + productId;
        
        // 恢复Redis库存
        redisUtil.increment(stockKey, quantity);
        
        // 恢复数据库库存
        Product product = productMapper.selectById(productId);
        if (product != null) {
            product.setAvailableStock(product.getAvailableStock() + quantity);
            product.setLockedStock(Math.max(0, product.getLockedStock() - quantity));
            productMapper.updateById(product);
        }
        
        log.info("恢复库存成功: productId={}, quantity={}", productId, quantity);
    }

    /**
     * 预热商品库存到Redis
     *
     * @param productId 商品ID
     */
    @Override
    public void warmUpStock(Long productId) {
        Product product = productMapper.selectById(productId);
        if (product != null) {
            String stockKey = RedisConstant.PRODUCT_STOCK_PREFIX + productId;
            redisUtil.set(stockKey, product.getAvailableStock(), RedisConstant.LONG_EXPIRE_TIME);
            log.info("商品库存预热成功: productId={}, stock={}", productId, product.getAvailableStock());
        }
    }

    /**
     * 将实体转换为VO
     *
     * @param product 商品实体
     * @return 商品VO
     */
    private ProductVO convertToVO(Product product) {
        ProductVO vo = new ProductVO();
        BeanUtils.copyProperties(product, vo);
        
        // 设置状态描述
        vo.setStatusDesc(getStatusDesc(product.getStatus()));
        
        // 获取分类名称
        if (product.getCategoryId() != null) {
            Category category = categoryMapper.selectById(product.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getName());
            }
        }
        
        return vo;
    }

    /**
     * 获取状态描述
     *
     * @param status 状态码
     * @return 状态描述
     */
    private String getStatusDesc(Integer status) {
        return switch (status) {
            case 0 -> "下架";
            case 1 -> "上架";
            case 2 -> "预售";
            default -> "未知";
        };
    }
}
