package com.community.group.leader.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.community.group.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 社区实体类
 * 存储社区的基本信息
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_community")
public class Community extends BaseEntity {

    /**
     * 社区名称
     */
    private String name;

    /**
     * 省份
     */
    private String province;

    /**
     * 城市
     */
    private String city;

    /**
     * 区县
     */
    private String district;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 经度
     */
    private Double longitude;

    /**
     * 纬度
     */
    private Double latitude;

    /**
     * 社区人数
     */
    private Integer memberCount;

    /**
     * 团长ID
     */
    private Long leaderId;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 社区描述
     */
    private String description;

    /**
     * 社区图片
     */
    private String image;
}
