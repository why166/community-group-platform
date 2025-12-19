package com.community.group.common.feign;

import com.community.group.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * 商品服务Feign客户端
 * 用于其他服务调用商品服务接口
 *
 * @author community-group
 * @since 1.0.0
 */
@FeignClient(name = "group-product-service", fallbackFactory = ProductFeignClientFallbackFactory.class)
public interface ProductFeignClient {

    /**
     * 获取商品信息
     *
     * @param productId 商品ID
     * @return 商品信息
     */
    @GetMapping("/api/product/{productId}")
    Result<ProductDTO> getProduct(@PathVariable("productId") Long productId);

    /**
     * 扣减商品库存
     *
     * @param productId 商品ID
     * @param quantity  数量
     * @return 操作结果
     */
    @PostMapping("/api/product/{productId}/deduct-stock")
    Result<Boolean> deductStock(@PathVariable("productId") Long productId,
                                @RequestParam("quantity") Integer quantity);

    /**
     * 恢复商品库存
     *
     * @param productId 商品ID
     * @param quantity  数量
     * @return 操作结果
     */
    @PostMapping("/api/product/{productId}/restore-stock")
    Result<Boolean> restoreStock(@PathVariable("productId") Long productId,
                                 @RequestParam("quantity") Integer quantity);

    /**
     * 执行秒杀
     *
     * @param seckillId 秒杀商品ID
     * @param userId    用户ID
     * @param quantity  数量
     * @return 操作结果
     */
    @PostMapping("/api/seckill/{seckillId}/do")
    Result<Boolean> doSeckill(@PathVariable("seckillId") Long seckillId,
                              @RequestParam("userId") Long userId,
                              @RequestParam(value = "quantity", defaultValue = "1") Integer quantity);

    /**
     * 获取秒杀商品信息
     *
     * @param seckillId 秒杀商品ID
     * @return 秒杀商品信息
     */
    @GetMapping("/api/seckill/{seckillId}")
    Result<SeckillProductDTO> getSeckillProduct(@PathVariable("seckillId") Long seckillId);

    /**
     * 商品DTO（用于Feign调用）
     */
    record ProductDTO(
            Long id,
            String name,
            String mainImage,
            BigDecimal originalPrice,
            BigDecimal groupPrice,
            Integer stock,
            Integer status,
            Integer groupSize
    ) {}

    /**
     * 秒杀商品DTO（用于Feign调用）
     */
    record SeckillProductDTO(
            Long id,
            Long productId,
            String productName,
            String productImage,
            BigDecimal seckillPrice,
            Integer seckillStock,
            Integer status
    ) {}
}
