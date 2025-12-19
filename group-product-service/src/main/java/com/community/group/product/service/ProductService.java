package com.community.group.product.service;

import com.community.group.common.result.PageResult;
import com.community.group.product.dto.ProductDTO;
import com.community.group.product.dto.ProductQueryDTO;
import com.community.group.product.vo.ProductVO;

import java.util.List;

/**
 * 商品服务接口
 * 提供商品的增删改查功能
 *
 * @author community-group
 * @since 1.0.0
 */
public interface ProductService {

    /**
     * 创建商品
     *
     * @param dto 商品参数
     * @return 商品ID
     */
    Long create(ProductDTO dto);

    /**
     * 更新商品
     *
     * @param dto 商品参数
     */
    void update(ProductDTO dto);

    /**
     * 根据ID获取商品信息
     *
     * @param id 商品ID
     * @return 商品信息
     */
    ProductVO getById(Long id);

    /**
     * 分页查询商品列表
     *
     * @param dto 查询参数
     * @return 分页结果
     */
    PageResult<ProductVO> page(ProductQueryDTO dto);

    /**
     * 获取热门商品列表
     *
     * @param limit 数量限制
     * @return 商品列表
     */
    List<ProductVO> listHot(Integer limit);

    /**
     * 商品上架
     *
     * @param id 商品ID
     */
    void onShelf(Long id);

    /**
     * 商品下架
     *
     * @param id 商品ID
     */
    void offShelf(Long id);

    /**
     * 删除商品
     *
     * @param id 商品ID
     */
    void delete(Long id);

    /**
     * 扣减库存
     *
     * @param productId 商品ID
     * @param quantity  数量
     * @return 是否成功
     */
    boolean deductStock(Long productId, Integer quantity);

    /**
     * 恢复库存
     *
     * @param productId 商品ID
     * @param quantity  数量
     */
    void restoreStock(Long productId, Integer quantity);

    /**
     * 预热商品库存到Redis
     *
     * @param productId 商品ID
     */
    void warmUpStock(Long productId);
}
