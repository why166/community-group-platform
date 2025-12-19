package com.community.group.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.group.common.constant.RedisConstant;
import com.community.group.common.exception.BusinessException;
import com.community.group.common.result.PageResult;
import com.community.group.common.result.ResultCode;
import com.community.group.common.util.RedisUtil;
import com.community.group.product.dto.SeckillProductDTO;
import com.community.group.product.entity.Product;
import com.community.group.product.entity.SeckillProduct;
import com.community.group.product.mapper.ProductMapper;
import com.community.group.product.mapper.SeckillProductMapper;
import com.community.group.product.service.SeckillService;
import com.community.group.product.vo.SeckillProductVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 秒杀服务实现类
 * 实现秒杀商品管理和秒杀功能，使用Redis预热库存
 *
 * @author community-group
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SeckillServiceImpl implements SeckillService {

    private final SeckillProductMapper seckillProductMapper;
    private final ProductMapper productMapper;
    private final RedisUtil redisUtil;
    private final RedissonClient redissonClient;

    /**
     * 创建秒杀活动
     *
     * @param dto 秒杀商品参数
     * @return 秒杀商品ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(SeckillProductDTO dto) {
        log.info("创建秒杀活动: productId={}", dto.getProductId());
        
        // 校验商品是否存在
        Product product = productMapper.selectById(dto.getProductId());
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        
        // 校验时间
        if (dto.getStartTime().isAfter(dto.getEndTime())) {
            throw new BusinessException("开始时间不能晚于结束时间");
        }
        
        SeckillProduct seckillProduct = new SeckillProduct();
        BeanUtils.copyProperties(dto, seckillProduct);
        seckillProduct.setSoldCount(0);
        seckillProduct.setStatus(0); // 未开始
        
        seckillProductMapper.insert(seckillProduct);
        
        // 更新商品为秒杀商品
        product.setIsSeckill(1);
        productMapper.updateById(product);
        
        log.info("创建秒杀活动成功: seckillId={}", seckillProduct.getId());
        return seckillProduct.getId();
    }

    /**
     * 更新秒杀活动
     *
     * @param dto 秒杀商品参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(SeckillProductDTO dto) {
        log.info("更新秒杀活动: id={}", dto.getId());
        
        SeckillProduct seckillProduct = seckillProductMapper.selectById(dto.getId());
        if (seckillProduct == null) {
            throw new BusinessException("秒杀活动不存在");
        }
        
        // 进行中的活动不能修改
        if (seckillProduct.getStatus() == 1) {
            throw new BusinessException("进行中的活动不能修改");
        }
        
        BeanUtils.copyProperties(dto, seckillProduct);
        seckillProductMapper.updateById(seckillProduct);
        
        log.info("更新秒杀活动成功: seckillId={}", dto.getId());
    }

    /**
     * 根据ID获取秒杀商品信息
     *
     * @param id 秒杀商品ID
     * @return 秒杀商品信息
     */
    @Override
    public SeckillProductVO getById(Long id) {
        SeckillProduct seckillProduct = seckillProductMapper.selectById(id);
        if (seckillProduct == null) {
            throw new BusinessException("秒杀活动不存在");
        }
        return convertToVO(seckillProduct);
    }

    /**
     * 分页查询秒杀商品列表
     *
     * @param status  状态
     * @param current 当前页
     * @param size    每页大小
     * @return 分页结果
     */
    @Override
    public PageResult<SeckillProductVO> page(Integer status, Long current, Long size) {
        LambdaQueryWrapper<SeckillProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(status != null, SeckillProduct::getStatus, status)
               .orderByDesc(SeckillProduct::getCreateTime);
        
        Page<SeckillProduct> page = new Page<>(current, size);
        Page<SeckillProduct> result = seckillProductMapper.selectPage(page, wrapper);
        
        List<SeckillProductVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(result.getCurrent(), result.getSize(), result.getTotal(), voList);
    }

    /**
     * 获取进行中的秒杀商品列表
     *
     * @return 秒杀商品列表
     */
    @Override
    public List<SeckillProductVO> listOngoing() {
        LambdaQueryWrapper<SeckillProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SeckillProduct::getStatus, 1)
               .orderByAsc(SeckillProduct::getEndTime);
        
        List<SeckillProduct> list = seckillProductMapper.selectList(wrapper);
        return list.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    /**
     * 取消秒杀活动
     *
     * @param id 秒杀商品ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id) {
        SeckillProduct seckillProduct = seckillProductMapper.selectById(id);
        if (seckillProduct == null) {
            throw new BusinessException("秒杀活动不存在");
        }
        
        seckillProduct.setStatus(3); // 已取消
        seckillProductMapper.updateById(seckillProduct);
        
        // 清除Redis缓存
        redisUtil.delete(RedisConstant.SECKILL_STOCK_PREFIX + id);
        
        log.info("取消秒杀活动成功: seckillId={}", id);
    }

    /**
     * 执行秒杀
     * 使用Redis预扣库存 + Redisson分布式锁防止超卖
     *
     * @param seckillId 秒杀商品ID
     * @param userId    用户ID
     * @param quantity  数量
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean doSeckill(Long seckillId, Long userId, Integer quantity) {
        log.info("执行秒杀: seckillId={}, userId={}, quantity={}", seckillId, userId, quantity);
        
        String stockKey = RedisConstant.SECKILL_STOCK_PREFIX + seckillId;
        String lockKey = RedisConstant.STOCK_LOCK_PREFIX + seckillId;
        
        // 获取分布式锁
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待10秒，锁持有30秒
            boolean locked = lock.tryLock(
                    RedisConstant.LOCK_WAIT_TIME, 
                    RedisConstant.LOCK_LEASE_TIME, 
                    TimeUnit.SECONDS
            );
            
            if (!locked) {
                log.warn("获取分布式锁失败: seckillId={}", seckillId);
                return false;
            }
            
            // 检查Redis库存
            Object stockObj = redisUtil.get(stockKey);
            int stock;
            if (stockObj == null) {
                // Redis中没有库存，从数据库获取并预热
                SeckillProduct sp = seckillProductMapper.selectById(seckillId);
                if (sp == null) {
                    throw new BusinessException("秒杀活动不存在");
                }
                // 计算剩余库存
                stock = sp.getSeckillStock() - (sp.getSoldCount() != null ? sp.getSoldCount() : 0);
                if (stock <= 0) {
                    throw new BusinessException(ResultCode.PRODUCT_SECKILL_SOLD_OUT);
                }
                // 预热到Redis
                redisUtil.set(stockKey, stock, RedisConstant.GROUP_EXPIRE_TIME);
                log.info("秒杀库存自动预热: seckillId={}, stock={}", seckillId, stock);
            } else {
                stock = Integer.parseInt(stockObj.toString());
            }
            
            if (stock < quantity) {
                throw new BusinessException(ResultCode.PRODUCT_SECKILL_SOLD_OUT);
            }
            
            // 扣减Redis库存
            redisUtil.decrement(stockKey, quantity);
            
            // 更新数据库
            SeckillProduct seckillProduct = seckillProductMapper.selectById(seckillId);
            if (seckillProduct == null) {
                redisUtil.increment(stockKey, quantity);
                throw new BusinessException("秒杀活动不存在");
            }
            
            // 检查活动状态
            if (seckillProduct.getStatus() != 1) {
                redisUtil.increment(stockKey, quantity);
                throw new BusinessException(ResultCode.PRODUCT_SECKILL_NOT_START);
            }
            
            // 更新秒杀商品库存
            seckillProduct.setSeckillStock(seckillProduct.getSeckillStock() - quantity);
            seckillProduct.setSoldCount(seckillProduct.getSoldCount() + quantity);
            seckillProductMapper.updateById(seckillProduct);
            
            log.info("秒杀成功: seckillId={}, userId={}", seckillId, userId);
            return true;
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("秒杀被中断: seckillId={}", seckillId, e);
            return false;
        } finally {
            // 释放锁
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 预热秒杀库存到Redis
     *
     * @param seckillId 秒杀商品ID
     */
    @Override
    public void warmUpSeckillStock(Long seckillId) {
        SeckillProduct seckillProduct = seckillProductMapper.selectById(seckillId);
        if (seckillProduct != null) {
            String stockKey = RedisConstant.SECKILL_STOCK_PREFIX + seckillId;
            redisUtil.set(stockKey, seckillProduct.getSeckillStock(), RedisConstant.GROUP_EXPIRE_TIME);
            log.info("秒杀库存预热成功: seckillId={}, stock={}", seckillId, seckillProduct.getSeckillStock());
        }
    }

    /**
     * 刷新秒杀活动状态
     * 根据时间自动更新活动状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refreshSeckillStatus() {
        LocalDateTime now = LocalDateTime.now();
        
        // 将未开始的活动更新为进行中
        LambdaQueryWrapper<SeckillProduct> startWrapper = new LambdaQueryWrapper<>();
        startWrapper.eq(SeckillProduct::getStatus, 0)
                   .le(SeckillProduct::getStartTime, now)
                   .gt(SeckillProduct::getEndTime, now);
        
        List<SeckillProduct> toStart = seckillProductMapper.selectList(startWrapper);
        for (SeckillProduct sp : toStart) {
            sp.setStatus(1);
            seckillProductMapper.updateById(sp);
            // 预热库存
            warmUpSeckillStock(sp.getId());
            log.info("秒杀活动开始: seckillId={}", sp.getId());
        }
        
        // 将进行中的活动更新为已结束
        LambdaQueryWrapper<SeckillProduct> endWrapper = new LambdaQueryWrapper<>();
        endWrapper.eq(SeckillProduct::getStatus, 1)
                 .le(SeckillProduct::getEndTime, now);
        
        List<SeckillProduct> toEnd = seckillProductMapper.selectList(endWrapper);
        for (SeckillProduct sp : toEnd) {
            sp.setStatus(2);
            seckillProductMapper.updateById(sp);
            // 清除Redis缓存
            redisUtil.delete(RedisConstant.SECKILL_STOCK_PREFIX + sp.getId());
            log.info("秒杀活动结束: seckillId={}", sp.getId());
        }
    }

    /**
     * 将实体转换为VO
     *
     * @param seckillProduct 秒杀商品实体
     * @return 秒杀商品VO
     */
    private SeckillProductVO convertToVO(SeckillProduct seckillProduct) {
        SeckillProductVO vo = new SeckillProductVO();
        BeanUtils.copyProperties(seckillProduct, vo);
        
        // 计算剩余库存
        vo.setRemainStock(seckillProduct.getSeckillStock());
        
        // 设置状态描述
        vo.setStatusDesc(getStatusDesc(seckillProduct.getStatus()));
        
        // 获取商品信息
        Product product = productMapper.selectById(seckillProduct.getProductId());
        if (product != null) {
            vo.setProductName(product.getName());
            vo.setProductImage(product.getMainImage());
            vo.setOriginalPrice(product.getGroupPrice());
            
            // 计算折扣率
            if (product.getGroupPrice() != null && product.getGroupPrice().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal discountRate = seckillProduct.getSeckillPrice()
                        .divide(product.getGroupPrice(), 2, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("10"));
                vo.setDiscountRate(discountRate);
            }
        }
        
        return vo;
    }

    /**
     * 预热即将开始的秒杀库存
     * 提前将即将开始的秒杀活动库存预热到Redis
     */
    @Override
    public void warmUpUpcomingSeckill() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime upcoming = now.plusMinutes(10); // 提前10分钟预热
        
        LambdaQueryWrapper<SeckillProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SeckillProduct::getStatus, 0) // 未开始
               .le(SeckillProduct::getStartTime, upcoming)
               .gt(SeckillProduct::getStartTime, now);
        
        List<SeckillProduct> upcomingList = seckillProductMapper.selectList(wrapper);
        for (SeckillProduct sp : upcomingList) {
            warmUpSeckillStock(sp.getId());
            log.info("预热即将开始的秒杀库存: seckillId={}", sp.getId());
        }
    }

    /**
     * 批量预热所有进行中的秒杀库存
     */
    @Override
    public void warmUpAllOngoingSeckill() {
        LambdaQueryWrapper<SeckillProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SeckillProduct::getStatus, 1); // 进行中
        
        List<SeckillProduct> ongoingList = seckillProductMapper.selectList(wrapper);
        for (SeckillProduct sp : ongoingList) {
            warmUpSeckillStock(sp.getId());
        }
        log.info("批量预热进行中的秒杀库存完成，共{}个", ongoingList.size());
    }

    /**
     * 获取状态描述
     *
     * @param status 状态码
     * @return 状态描述
     */
    private String getStatusDesc(Integer status) {
        return switch (status) {
            case 0 -> "未开始";
            case 1 -> "进行中";
            case 2 -> "已结束";
            case 3 -> "已取消";
            default -> "未知";
        };
    }
}
