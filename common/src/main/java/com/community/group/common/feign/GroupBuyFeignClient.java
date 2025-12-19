package com.community.group.common.feign;

import com.community.group.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 拼团服务Feign客户端
 * 用于其他服务调用拼团服务接口
 *
 * @author community-group
 * @since 1.0.0
 */
@FeignClient(name = "group-service", fallbackFactory = GroupBuyFeignClientFallbackFactory.class)
public interface GroupBuyFeignClient {

    /**
     * 创建拼团
     *
     * @param dto 创建拼团参数
     * @return 拼团ID
     */
    @PostMapping("/api/group/create")
    Result<Long> create(@RequestBody GroupBuyCreateDTO dto);

    /**
     * 参与拼团
     *
     * @param dto 参与拼团参数
     * @return 成员ID
     */
    @PostMapping("/api/group/join")
    Result<Long> join(@RequestBody GroupBuyJoinDTO dto);

    /**
     * 获取拼团详情
     *
     * @param groupId 拼团ID
     * @return 拼团详情
     */
    @GetMapping("/api/group/{groupId}")
    Result<GroupBuyDTO> getById(@PathVariable("groupId") Long groupId);

    /**
     * 获取可参与的拼团列表
     *
     * @param productId   商品ID
     * @param communityId 社区ID
     * @param limit       数量限制
     * @return 拼团列表
     */
    @GetMapping("/api/group/available")
    Result<List<GroupBuyDTO>> listAvailable(@RequestParam("productId") Long productId,
                                            @RequestParam(value = "communityId", required = false) Long communityId,
                                            @RequestParam(value = "limit", defaultValue = "5") Integer limit);

    /**
     * 取消拼团
     *
     * @param groupId 拼团ID
     * @param userId  用户ID
     * @return 操作结果
     */
    @PostMapping("/api/group/{groupId}/cancel")
    Result<Void> cancel(@PathVariable("groupId") Long groupId,
                        @RequestParam("userId") Long userId);

    /**
     * 创建拼团DTO
     */
    record GroupBuyCreateDTO(
            Long productId,
            String productName,
            String productImage,
            BigDecimal groupPrice,
            Integer requiredCount,
            Long leaderUserId,
            String leaderNickname,
            String leaderAvatar,
            Long communityId,
            Integer quantity,
            Integer validHours,
            Integer type
    ) {}

    /**
     * 参与拼团DTO
     */
    record GroupBuyJoinDTO(
            Long groupId,
            Long userId,
            String nickname,
            String avatar,
            Integer quantity
    ) {}

    /**
     * 拼团DTO
     */
    record GroupBuyDTO(
            Long id,
            String groupNo,
            Long productId,
            String productName,
            BigDecimal groupPrice,
            Integer requiredCount,
            Integer currentCount,
            Integer remainCount,
            Long leaderUserId,
            LocalDateTime expireTime,
            Long remainSeconds,
            Integer status,
            String statusDesc
    ) {}
}
