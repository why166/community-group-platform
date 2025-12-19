package com.community.group.leader.service;

import com.community.group.common.result.PageResult;
import com.community.group.leader.dto.CommissionWithdrawDTO;
import com.community.group.leader.vo.CommissionRecordVO;

import java.math.BigDecimal;

/**
 * 佣金服务接口
 * 提供佣金结算、提现、查询等功能
 *
 * @author community-group
 * @since 1.0.0
 */
public interface CommissionService {

    /**
     * 记录佣金收入
     *
     * @param leaderId        团长ID
     * @param orderId         订单ID
     * @param orderAmount     订单金额
     * @param commissionRate  佣金比例
     */
    void recordIncome(Long leaderId, Long orderId, BigDecimal orderAmount, BigDecimal commissionRate);

    /**
     * 佣金提现申请
     *
     * @param dto 提现参数
     * @return 提现记录ID
     */
    Long withdraw(CommissionWithdrawDTO dto);

    /**
     * 结算佣金
     *
     * @param recordId 佣金记录ID
     */
    void settle(Long recordId);

    /**
     * 分页查询佣金记录
     *
     * @param leaderId 团长ID
     * @param type     类型
     * @param current  当前页
     * @param size     每页大小
     * @return 分页结果
     */
    PageResult<CommissionRecordVO> page(Long leaderId, Integer type, Long current, Long size);

    /**
     * 获取团长佣金统计
     *
     * @param leaderId 团长ID
     * @return 佣金统计信息
     */
    CommissionStatVO getStatistics(Long leaderId);

    /**
     * 批量结算佣金
     * 将所有待结算的佣金记录进行结算
     *
     * @return 结算的记录数
     */
    int batchSettle();

    /**
     * 按团长批量结算佣金
     *
     * @param leaderId 团长ID
     * @return 结算的记录数
     */
    int batchSettleByLeader(Long leaderId);

    /**
     * 升级团长佣金等级
     * 根据累计销售额自动升级佣金比例
     *
     * @param leaderId 团长ID
     */
    void upgradeCommissionLevel(Long leaderId);

    /**
     * 批量升级所有团长佣金等级
     *
     * @return 升级的团长数
     */
    int batchUpgradeCommissionLevel();

    /**
     * 佣金统计VO内部类
     */
    record CommissionStatVO(
            BigDecimal totalCommission,
            BigDecimal availableCommission,
            BigDecimal withdrawnCommission,
            BigDecimal pendingCommission
    ) {}
}
