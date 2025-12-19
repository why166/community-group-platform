package com.community.group.leader.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 社区VO
 * 用于返回社区信息给前端
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@Schema(description = "社区信息")
public class CommunityVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 社区ID
     */
    @Schema(description = "社区ID")
    private Long id;

    /**
     * 社区名称
     */
    @Schema(description = "社区名称")
    private String name;

    /**
     * 省份
     */
    @Schema(description = "省份")
    private String province;

    /**
     * 城市
     */
    @Schema(description = "城市")
    private String city;

    /**
     * 区县
     */
    @Schema(description = "区县")
    private String district;

    /**
     * 完整地址
     */
    @Schema(description = "完整地址")
    private String fullAddress;

    /**
     * 详细地址
     */
    @Schema(description = "详细地址")
    private String address;

    /**
     * 经度
     */
    @Schema(description = "经度")
    private Double longitude;

    /**
     * 纬度
     */
    @Schema(description = "纬度")
    private Double latitude;

    /**
     * 社区人数
     */
    @Schema(description = "社区人数")
    private Integer memberCount;

    /**
     * 团长ID
     */
    @Schema(description = "团长ID")
    private Long leaderId;

    /**
     * 团长姓名
     */
    @Schema(description = "团长姓名")
    private String leaderName;

    /**
     * 状态：0-禁用，1-启用
     */
    @Schema(description = "状态")
    private Integer status;

    /**
     * 状态描述
     */
    @Schema(description = "状态描述")
    private String statusDesc;

    /**
     * 社区描述
     */
    @Schema(description = "社区描述")
    private String description;

    /**
     * 社区图片
     */
    @Schema(description = "社区图片")
    private String image;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
