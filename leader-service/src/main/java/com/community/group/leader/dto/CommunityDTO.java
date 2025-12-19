package com.community.group.leader.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * 社区DTO
 * 用于接收社区创建和更新的请求参数
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@Schema(description = "社区参数")
public class CommunityDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 社区ID（更新时使用）
     */
    @Schema(description = "社区ID", example = "1")
    private Long id;

    /**
     * 社区名称
     */
    @Schema(description = "社区名称", required = true, example = "阳光花园小区")
    @NotBlank(message = "社区名称不能为空")
    private String name;

    /**
     * 省份
     */
    @Schema(description = "省份", required = true, example = "广东省")
    @NotBlank(message = "省份不能为空")
    private String province;

    /**
     * 城市
     */
    @Schema(description = "城市", required = true, example = "深圳市")
    @NotBlank(message = "城市不能为空")
    private String city;

    /**
     * 区县
     */
    @Schema(description = "区县", required = true, example = "南山区")
    @NotBlank(message = "区县不能为空")
    private String district;

    /**
     * 详细地址
     */
    @Schema(description = "详细地址", required = true, example = "科技园路1号")
    @NotBlank(message = "详细地址不能为空")
    private String address;

    /**
     * 经度
     */
    @Schema(description = "经度", example = "113.9442")
    private Double longitude;

    /**
     * 纬度
     */
    @Schema(description = "纬度", example = "22.5329")
    private Double latitude;

    /**
     * 社区人数
     */
    @Schema(description = "社区人数", example = "1000")
    private Integer memberCount;

    /**
     * 社区描述
     */
    @Schema(description = "社区描述", example = "阳光花园小区，环境优美")
    private String description;

    /**
     * 社区图片
     */
    @Schema(description = "社区图片", example = "https://example.com/community.jpg")
    private String image;
}
