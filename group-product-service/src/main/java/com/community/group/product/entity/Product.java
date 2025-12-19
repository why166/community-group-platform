package com.community.group.product.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.community.group.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品实体类
 * 存储团购商品的基本信息
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_product")
public class Product extends BaseEntity {

    /**
     * 商品名称
     */
    private String name;

    /**
     * 商品副标题
     */
    private String subtitle;

    /**
     * 商品分类ID
     */
    private Long categoryId;

    /**
     * 商品主图
     */
    private String mainImage;

    /**
     * 商品图片列表（JSON数组）
     */
    private String images;

    /**
     * 商品详情（富文本）
     */
    private String detail;

    /**
     * 原价
     */
    private BigDecimal originalPrice;

    /**
     * 团购价
     */
    private BigDecimal groupPrice;

    /**
     * 成本价
     */
    private BigDecimal costPrice;

    /**
     * 总库存
     */
    private Integer totalStock;

    /**
     * 可用库存
     */
    private Integer availableStock;

    /**
     * 锁定库存（已下单未支付）
     */
    private Integer lockedStock;

    /**
     * 销量
     */
    private Integer salesCount;

    /**
     * 单位
     */
    private String unit;

    /**
     * 重量（克）
     */
    private Integer weight;

    /**
     * 商品规格
     */
    private String specification;

    /**
     * 状态：0-下架，1-上架，2-预售
     */
    private Integer status;

    /**
     * 预售开始时间
     */
    private LocalDateTime presaleStartTime;

    /**
     * 预售结束时间
     */
    private LocalDateTime presaleEndTime;

    /**
     * 是否为秒杀商品：0-否，1-是
     */
    private Integer isSeckill;

    /**
     * 排序值
     */
    private Integer sortOrder;

    /**
     * 开团人数（几人可开团）
     */
    private Integer groupSize;
}
