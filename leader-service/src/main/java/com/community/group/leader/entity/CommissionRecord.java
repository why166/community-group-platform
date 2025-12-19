package com.community.group.leader.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.community.group.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 佣金记录实体类
 * 存储团长的佣金收入和提现记录
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_commission_record")
public class CommissionRecord extends BaseEntity {

    /**
     * 团长ID
     */
    private Long leaderId;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单金额
     */
    private BigDecimal orderAmount;

    /**
     * 佣金比例
     */
    private BigDecimal commissionRate;

    /**
     * 佣金金额
     */
    private BigDecimal commissionAmount;

    /**
     * 类型：1-佣金收入，2-佣金提现
     */
    private Integer type;

    /**
     * 状态：0-待结算，1-已结算，2-已提现，3-提现失败
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
