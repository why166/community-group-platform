package com.community.group.leader.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.community.group.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 团长实体类
 * 存储团长的基本信息
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_leader")
public class Leader extends BaseEntity {

    /**
     * 团长姓名
     */
    private String name;

    /**
     * 手机号码
     */
    private String phone;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 所属社区ID
     */
    private Long communityId;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 佣金比例（百分比）
     */
    private BigDecimal commissionRate;

    /**
     * 累计佣金
     */
    private BigDecimal totalCommission;

    /**
     * 可提现佣金
     */
    private BigDecimal availableCommission;

    /**
     * 已提现佣金
     */
    private BigDecimal withdrawnCommission;

    /**
     * 状态：0-待审核，1-审核通过，2-审核拒绝，3-已禁用
     */
    private Integer status;

    /**
     * 审核备注
     */
    private String auditRemark;

    /**
     * 银行卡号
     */
    private String bankCard;

    /**
     * 开户银行
     */
    private String bankName;

    /**
     * 开户人姓名
     */
    private String bankAccountName;
}
