package com.community.group.common.feign;

import com.community.group.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 商品服务Feign客户端降级工厂
 * 当商品服务不可用时提供降级处理
 *
 * @author community-group
 * @since 1.0.0
 */
@Slf4j
@Component
public class ProductFeignClientFallbackFactory implements FallbackFactory<ProductFeignClient> {

    @Override
    public ProductFeignClient create(Throwable cause) {
        log.error("商品服务调用失败", cause);
        return new ProductFeignClient() {
            @Override
            public Result<ProductDTO> getProduct(Long productId) {
                log.error("获取商品信息失败: productId={}", productId);
                return Result.fail("商品服务暂不可用");
            }

            @Override
            public Result<Boolean> deductStock(Long productId, Integer quantity) {
                log.error("扣减库存失败: productId={}, quantity={}", productId, quantity);
                return Result.fail("商品服务暂不可用");
            }

            @Override
            public Result<Boolean> restoreStock(Long productId, Integer quantity) {
                log.error("恢复库存失败: productId={}, quantity={}", productId, quantity);
                return Result.fail("商品服务暂不可用");
            }

            @Override
            public Result<Boolean> doSeckill(Long seckillId, Long userId, Integer quantity) {
                log.error("秒杀失败: seckillId={}, userId={}", seckillId, userId);
                return Result.fail("商品服务暂不可用");
            }

            @Override
            public Result<SeckillProductDTO> getSeckillProduct(Long seckillId) {
                log.error("获取秒杀商品信息失败: seckillId={}", seckillId);
                return Result.fail("商品服务暂不可用");
            }
        };
    }
}
