package com.community.group.common.feign;

import com.community.group.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * 拼团服务Feign客户端降级工厂
 * 当拼团服务不可用时提供降级处理
 *
 * @author community-group
 * @since 1.0.0
 */
@Slf4j
@Component
public class GroupBuyFeignClientFallbackFactory implements FallbackFactory<GroupBuyFeignClient> {

    @Override
    public GroupBuyFeignClient create(Throwable cause) {
        log.error("拼团服务调用失败", cause);
        return new GroupBuyFeignClient() {
            @Override
            public Result<Long> create(GroupBuyCreateDTO dto) {
                log.error("创建拼团失败: productId={}", dto.productId());
                return Result.fail("拼团服务暂不可用");
            }

            @Override
            public Result<Long> join(GroupBuyJoinDTO dto) {
                log.error("参与拼团失败: groupId={}", dto.groupId());
                return Result.fail("拼团服务暂不可用");
            }

            @Override
            public Result<GroupBuyDTO> getById(Long groupId) {
                log.error("获取拼团详情失败: groupId={}", groupId);
                return Result.fail("拼团服务暂不可用");
            }

            @Override
            public Result<List<GroupBuyDTO>> listAvailable(Long productId, Long communityId, Integer limit) {
                log.error("获取可参与拼团列表失败: productId={}", productId);
                return Result.success(Collections.emptyList());
            }

            @Override
            public Result<Void> cancel(Long groupId, Long userId) {
                log.error("取消拼团失败: groupId={}", groupId);
                return Result.fail("拼团服务暂不可用");
            }
        };
    }
}
