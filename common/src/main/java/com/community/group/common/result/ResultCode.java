package com.community.group.common.result;

import lombok.Getter;

/**
 * 响应状态码枚举
 * 定义系统中所有的响应状态码和对应的消息
 *
 * @author community-group
 * @since 1.0.0
 */
@Getter
public enum ResultCode {

    /**
     * 操作成功
     */
    SUCCESS(200, "操作成功"),

    /**
     * 操作失败
     */
    FAIL(500, "操作失败"),

    /**
     * 参数错误
     */
    PARAM_ERROR(400, "参数错误"),

    /**
     * 未授权
     */
    UNAUTHORIZED(401, "未授权，请先登录"),

    /**
     * 禁止访问
     */
    FORBIDDEN(403, "禁止访问"),

    /**
     * 资源不存在
     */
    NOT_FOUND(404, "资源不存在"),

    /**
     * 请求方法不支持
     */
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),

    /**
     * 服务器内部错误
     */
    INTERNAL_ERROR(500, "服务器内部错误"),

    /**
     * 服务不可用
     */
    SERVICE_UNAVAILABLE(503, "服务不可用"),

    // ==================== 业务错误码 ====================

    /**
     * 团长相关错误码 (1000-1999)
     */
    LEADER_NOT_FOUND(1001, "团长不存在"),
    LEADER_ALREADY_EXISTS(1002, "团长已存在"),
    LEADER_STATUS_ERROR(1003, "团长状态异常"),
    LEADER_AUDIT_PENDING(1004, "团长审核中"),
    LEADER_AUDIT_REJECTED(1005, "团长审核未通过"),

    /**
     * 商品相关错误码 (2000-2999)
     */
    PRODUCT_NOT_FOUND(2001, "商品不存在"),
    PRODUCT_OFF_SHELF(2002, "商品已下架"),
    PRODUCT_STOCK_NOT_ENOUGH(2003, "商品库存不足"),
    PRODUCT_SECKILL_NOT_START(2004, "秒杀活动未开始"),
    PRODUCT_SECKILL_END(2005, "秒杀活动已结束"),
    PRODUCT_SECKILL_SOLD_OUT(2006, "秒杀商品已售罄"),

    /**
     * 拼团相关错误码 (3000-3999)
     */
    GROUP_NOT_FOUND(3001, "拼团不存在"),
    GROUP_ALREADY_FULL(3002, "拼团人数已满"),
    GROUP_EXPIRED(3003, "拼团已过期"),
    GROUP_ALREADY_JOINED(3004, "已参与该拼团"),
    GROUP_CREATE_FAIL(3005, "创建拼团失败"),
    GROUP_JOIN_FAIL(3006, "参与拼团失败"),

    /**
     * 社区相关错误码 (4000-4999)
     */
    COMMUNITY_NOT_FOUND(4001, "社区不存在"),
    COMMUNITY_ALREADY_EXISTS(4002, "社区已存在");

    /**
     * 状态码
     */
    private final Integer code;

    /**
     * 消息
     */
    private final String message;

    /**
     * 构造函数
     *
     * @param code    状态码
     * @param message 消息
     */
    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
