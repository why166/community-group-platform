package com.community.group.common.constant;

/**
 * Redis 常量类
 * 定义Redis中使用的所有key前缀和过期时间
 *
 * @author community-group
 * @since 1.0.0
 */
public class RedisConstant {

    /**
     * 私有构造函数，防止实例化
     */
    private RedisConstant() {
    }

    // ==================== Key前缀 ====================

    /**
     * 团长信息缓存前缀
     */
    public static final String LEADER_INFO_PREFIX = "leader:info:";

    /**
     * 团长佣金比例配置前缀
     */
    public static final String LEADER_COMMISSION_RATE_PREFIX = "leader:commission:rate:";

    /**
     * 社区信息缓存前缀
     */
    public static final String COMMUNITY_INFO_PREFIX = "community:info:";

    /**
     * 商品信息缓存前缀
     */
    public static final String PRODUCT_INFO_PREFIX = "product:info:";

    /**
     * 商品库存缓存前缀
     */
    public static final String PRODUCT_STOCK_PREFIX = "product:stock:";

    /**
     * 秒杀商品库存前缀
     */
    public static final String SECKILL_STOCK_PREFIX = "seckill:stock:";

    /**
     * 秒杀商品信息前缀
     */
    public static final String SECKILL_PRODUCT_PREFIX = "seckill:product:";

    /**
     * 拼团信息缓存前缀
     */
    public static final String GROUP_INFO_PREFIX = "group:info:";

    /**
     * 拼团锁前缀
     */
    public static final String GROUP_LOCK_PREFIX = "group:lock:";

    /**
     * 库存锁前缀
     */
    public static final String STOCK_LOCK_PREFIX = "stock:lock:";

    // ==================== 过期时间（秒） ====================

    /**
     * 默认缓存过期时间：1小时
     */
    public static final long DEFAULT_EXPIRE_TIME = 3600L;

    /**
     * 短期缓存过期时间：5分钟
     */
    public static final long SHORT_EXPIRE_TIME = 300L;

    /**
     * 长期缓存过期时间：24小时
     */
    public static final long LONG_EXPIRE_TIME = 86400L;

    /**
     * 拼团过期时间：24小时
     */
    public static final long GROUP_EXPIRE_TIME = 86400L;

    /**
     * 分布式锁等待时间：10秒
     */
    public static final long LOCK_WAIT_TIME = 10L;

    /**
     * 分布式锁持有时间：30秒
     */
    public static final long LOCK_LEASE_TIME = 30L;
}
