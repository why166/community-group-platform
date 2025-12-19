package com.community.group.leader.task;

import com.community.group.leader.service.CommissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 佣金定时任务
 * 定时结算佣金和升级团长等级
 *
 * @author community-group
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CommissionTask {

    private final CommissionService commissionService;

    /**
     * 批量结算佣金
     * 每天凌晨2点执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void batchSettleCommission() {
        log.info("定时任务：开始批量结算佣金");
        try {
            int count = commissionService.batchSettle();
            log.info("定时任务：批量结算佣金完成，共结算{}条记录", count);
        } catch (Exception e) {
            log.error("定时任务：批量结算佣金失败", e);
        }
    }

    /**
     * 批量升级团长佣金等级
     * 每天凌晨3点执行
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void batchUpgradeCommissionLevel() {
        log.info("定时任务：开始批量升级团长佣金等级");
        try {
            int count = commissionService.batchUpgradeCommissionLevel();
            log.info("定时任务：批量升级团长佣金等级完成，共升级{}位团长", count);
        } catch (Exception e) {
            log.error("定时任务：批量升级团长佣金等级失败", e);
        }
    }
}
