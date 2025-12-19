package com.community.group.groupbuy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.community.group.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 拼团实体类
 * 存储拼团活动的基本信息
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_group_buy")
public class GroupBuy extends BaseEntity {

    /**
     * 拼团编号
     */
    private String groupNo;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 商品图片
     */
    private String productImage;

    /**
     * 团购价格
     */
    private BigDecimal groupPrice;

    /**
     * 成团人数
     */
    private Integer requiredCount;

    /**
     * 已参团人数
     */
    private Integer currentCount;

    /**
     * 团长用户ID
     */
    private Long leaderUserId;

    /**
     * 社区ID
     */
    private Long communityId;

    /**
     * 过期时间
     */
    private LocalDateTime expireTime;

    /**
     * 状态：0-拼团中，1-拼团成功，2-拼团失败，3-已取消
     */
    private Integer status;

    /**
     * 拼团类型：1-普通拼团，2-老带新拼团，3-阶梯拼团
     */
    private Integer type;

    /**
     * 备注
     */
    private String remark;
}
