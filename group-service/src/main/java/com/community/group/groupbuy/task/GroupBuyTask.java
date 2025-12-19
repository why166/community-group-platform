package com.community.group.groupbuy.task;

import com.community.group.groupbuy.service.GroupBuyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 拼团定时任务
 * 定时处理过期拼团
 *
 * @author community-group
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GroupBuyTask {

    private final GroupBuyService groupBuyService;

    /**
     * 处理过期拼团
     * 每分钟执行一次
     */
    @Scheduled(cron = "0 * * * * ?")
    public void handleExpiredGroups() {
        log.info("定时任务：开始处理过期拼团");
        try {
            groupBuyService.handleExpired();
        } catch (Exception e) {
            log.error("处理过期拼团失败", e);
        }
    }
}
