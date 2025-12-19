package com.community.group.common.feign;

import com.community.group.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * 团长服务Feign客户端
 * 用于其他服务调用团长服务接口
 *
 * @author community-group
 * @since 1.0.0
 */
@FeignClient(name = "leader-service", fallbackFactory = LeaderFeignClientFallbackFactory.class)
public interface LeaderFeignClient {

    /**
     * 获取团长信息
     *
     * @param leaderId 团长ID
     * @return 团长信息
     */
    @GetMapping("/api/leader/{leaderId}")
    Result<LeaderDTO> getLeader(@PathVariable("leaderId") Long leaderId);

    /**
     * 记录佣金收入
     *
     * @param leaderId       团长ID
     * @param orderId        订单ID
     * @param orderAmount    订单金额
     * @param commissionRate 佣金比例
     * @return 操作结果
     */
    @PostMapping("/api/commission/record")
    Result<Void> recordCommission(@RequestParam("leaderId") Long leaderId,
                                  @RequestParam("orderId") Long orderId,
                                  @RequestParam("orderAmount") BigDecimal orderAmount,
                                  @RequestParam("commissionRate") BigDecimal commissionRate);

    /**
     * 获取社区信息
     *
     * @param communityId 社区ID
     * @return 社区信息
     */
    @GetMapping("/api/community/{communityId}")
    Result<CommunityDTO> getCommunity(@PathVariable("communityId") Long communityId);

    /**
     * 团长DTO
     */
    record LeaderDTO(
            Long id,
            String name,
            String phone,
            Long communityId,
            BigDecimal commissionRate,
            BigDecimal totalCommission,
            BigDecimal availableCommission,
            Integer status
    ) {}

    /**
     * 社区DTO
     */
    record CommunityDTO(
            Long id,
            String name,
            String province,
            String city,
            String district,
            String address,
            Long leaderId,
            Integer status
    ) {}
}
