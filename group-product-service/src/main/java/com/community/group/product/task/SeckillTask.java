package com.community.group.product.task;

import com.community.group.product.service.SeckillService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 秒杀定时任务
 * 定时刷新秒杀活动状态和预热库存
 *
 * @author community-group
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SeckillTask {

    private final SeckillService seckillService;

    /**
     * 刷新秒杀活动状态
     * 每分钟执行一次，自动开始/结束秒杀活动
     */
    @Scheduled(cron = "0 * * * * ?")
    public void refreshSeckillStatus() {
        log.debug("定时任务：刷新秒杀活动状态");
        try {
            seckillService.refreshSeckillStatus();
        } catch (Exception e) {
            log.error("定时任务：刷新秒杀活动状态失败", e);
        }
    }

    /**
     * 预热即将开始的秒杀库存
     * 每5分钟执行一次，提前预热库存到Redis
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void warmUpUpcomingSeckill() {
        log.debug("定时任务：预热即将开始的秒杀库存");
        try {
            seckillService.warmUpUpcomingSeckill();
        } catch (Exception e) {
            log.error("定时任务：预热秒杀库存失败", e);
        }
    }
}
