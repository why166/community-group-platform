package com.community.group.product.service;

import com.community.group.common.result.PageResult;
import com.community.group.product.dto.SeckillProductDTO;
import com.community.group.product.vo.SeckillProductVO;

import java.util.List;

/**
 * 秒杀服务接口
 * 提供秒杀商品的管理和秒杀功能
 *
 * @author community-group
 * @since 1.0.0
 */
public interface SeckillService {

    /**
     * 创建秒杀活动
     *
     * @param dto 秒杀商品参数
     * @return 秒杀商品ID
     */
    Long create(SeckillProductDTO dto);

    /**
     * 更新秒杀活动
     *
     * @param dto 秒杀商品参数
     */
    void update(SeckillProductDTO dto);

    /**
     * 根据ID获取秒杀商品信息
     *
     * @param id 秒杀商品ID
     * @return 秒杀商品信息
     */
    SeckillProductVO getById(Long id);

    /**
     * 分页查询秒杀商品列表
     *
     * @param status  状态
     * @param current 当前页
     * @param size    每页大小
     * @return 分页结果
     */
    PageResult<SeckillProductVO> page(Integer status, Long current, Long size);

    /**
     * 获取进行中的秒杀商品列表
     *
     * @return 秒杀商品列表
     */
    List<SeckillProductVO> listOngoing();

    /**
     * 取消秒杀活动
     *
     * @param id 秒杀商品ID
     */
    void cancel(Long id);

    /**
     * 执行秒杀
     *
     * @param seckillId 秒杀商品ID
     * @param userId    用户ID
     * @param quantity  数量
     * @return 是否成功
     */
    boolean doSeckill(Long seckillId, Long userId, Integer quantity);

    /**
     * 预热秒杀库存到Redis
     *
     * @param seckillId 秒杀商品ID
     */
    void warmUpSeckillStock(Long seckillId);

    /**
     * 刷新秒杀活动状态
     */
    void refreshSeckillStatus();

    /**
     * 预热即将开始的秒杀库存
     * 提前将即将开始的秒杀活动库存预热到Redis
     */
    void warmUpUpcomingSeckill();

    /**
     * 批量预热所有进行中的秒杀库存
     */
    void warmUpAllOngoingSeckill();
}
