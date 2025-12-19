package com.community.group.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.io.Serializable;

/**
 * 分页查询参数DTO
 * 用于接收分页查询的请求参数
 *
 * @author community-group
 * @since 1.0.0
 */
@Data
@Schema(description = "分页查询参数")
public class PageDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 当前页码，默认为1
     */
    @Schema(description = "当前页码", example = "1")
    @Min(value = 1, message = "页码最小为1")
    private Long current = 1L;

    /**
     * 每页大小，默认为10
     */
    @Schema(description = "每页大小", example = "10")
    @Min(value = 1, message = "每页大小最小为1")
    @Max(value = 100, message = "每页大小最大为100")
    private Long size = 10L;

    /**
     * 排序字段
     */
    @Schema(description = "排序字段", example = "createTime")
    private String orderBy;

    /**
     * 排序方式：asc-升序，desc-降序
     */
    @Schema(description = "排序方式", example = "desc")
    private String orderDirection = "desc";

    /**
     * 获取分页偏移量
     *
     * @return 偏移量
     */
    public Long getOffset() {
        return (current - 1) * size;
    }
}
