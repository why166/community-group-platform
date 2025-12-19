package com.community.group.groupbuy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.community.group.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 拼团成员实体类
 * 存储参与拼团的成员信息
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_group_member")
public class GroupMember extends BaseEntity {

    /**
     * 拼团ID
     */
    private Long groupId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户昵称
     */
    private String nickname;

    /**
     * 用户头像
     */
    private String avatar;

    /**
     * 购买数量
     */
    private Integer quantity;

    /**
     * 支付金额
     */
    private BigDecimal payAmount;

    /**
     * 是否为团长：0-否，1-是
     */
    private Integer isLeader;

    /**
     * 状态：0-待支付，1-已支付，2-已退款
     */
    private Integer status;

    /**
     * 订单ID
     */
    private Long orderId;
}
