package com.community.group.common.feign;

import com.community.group.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 团长服务Feign客户端降级工厂
 * 当团长服务不可用时提供降级处理
 *
 * @author community-group
 * @since 1.0.0
 */
@Slf4j
@Component
public class LeaderFeignClientFallbackFactory implements FallbackFactory<LeaderFeignClient> {

    @Override
    public LeaderFeignClient create(Throwable cause) {
        log.error("团长服务调用失败", cause);
        return new LeaderFeignClient() {
            @Override
            public Result<LeaderDTO> getLeader(Long leaderId) {
                log.error("获取团长信息失败: leaderId={}", leaderId);
                return Result.fail("团长服务暂不可用");
            }

            @Override
            public Result<Void> recordCommission(Long leaderId, Long orderId, 
                                                  BigDecimal orderAmount, BigDecimal commissionRate) {
                log.error("记录佣金失败: leaderId={}, orderId={}", leaderId, orderId);
                return Result.fail("团长服务暂不可用");
            }

            @Override
            public Result<CommunityDTO> getCommunity(Long communityId) {
                log.error("获取社区信息失败: communityId={}", communityId);
                return Result.fail("团长服务暂不可用");
            }
        };
    }
}
