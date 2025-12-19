package com.community.group.leader.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.group.common.exception.BusinessException;
import com.community.group.common.result.PageResult;
import com.community.group.common.result.ResultCode;
import com.community.group.leader.dto.CommissionWithdrawDTO;
import com.community.group.leader.entity.CommissionRecord;
import com.community.group.leader.entity.Leader;
import com.community.group.leader.mapper.CommissionRecordMapper;
import com.community.group.leader.mapper.LeaderMapper;
import com.community.group.leader.config.CommissionConfig;
import com.community.group.leader.service.CommissionService;
import com.community.group.leader.vo.CommissionRecordVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 佣金服务实现类
 * 实现佣金结算、提现、查询等功能
 *
 * @author community-group
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommissionServiceImpl implements CommissionService {

    private final CommissionRecordMapper commissionRecordMapper;
    private final LeaderMapper leaderMapper;
    private final CommissionConfig commissionConfig;

    /**
     * 记录佣金收入
     * 创建佣金记录，更新团长累计佣金
     *
     * @param leaderId       团长ID
     * @param orderId        订单ID
     * @param orderAmount    订单金额
     * @param commissionRate 佣金比例
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordIncome(Long leaderId, Long orderId, BigDecimal orderAmount, 
                             BigDecimal commissionRate) {
        log.info("记录佣金收入: leaderId={}, orderId={}, amount={}", leaderId, orderId, orderAmount);
        
        // 计算佣金金额
        BigDecimal commissionAmount = orderAmount.multiply(commissionRate)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        
        // 创建佣金记录
        CommissionRecord record = new CommissionRecord();
        record.setLeaderId(leaderId);
        record.setOrderId(orderId);
        record.setOrderAmount(orderAmount);
        record.setCommissionRate(commissionRate);
        record.setCommissionAmount(commissionAmount);
        record.setType(1); // 佣金收入
        record.setStatus(0); // 待结算
        
        commissionRecordMapper.insert(record);
        log.info("佣金记录创建成功: recordId={}", record.getId());
    }

    /**
     * 佣金提现申请
     * 校验可提现金额，创建提现记录
     *
     * @param dto 提现参数
     * @return 提现记录ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long withdraw(CommissionWithdrawDTO dto) {
        log.info("佣金提现申请: leaderId={}, amount={}", dto.getLeaderId(), dto.getAmount());
        
        Leader leader = leaderMapper.selectById(dto.getLeaderId());
        if (leader == null) {
            throw new BusinessException(ResultCode.LEADER_NOT_FOUND);
        }
        
        // 校验可提现金额
        if (leader.getAvailableCommission().compareTo(dto.getAmount()) < 0) {
            throw new BusinessException("可提现金额不足");
        }
        
        // 校验最低提现金额（使用Nacos动态配置）
        if (dto.getAmount().compareTo(commissionConfig.getMinWithdrawAmount()) < 0) {
            throw new BusinessException("提现金额不能低于" + commissionConfig.getMinWithdrawAmount() + "元");
        }
        
        // 创建提现记录
        CommissionRecord record = new CommissionRecord();
        record.setLeaderId(dto.getLeaderId());
        record.setCommissionAmount(dto.getAmount());
        record.setType(2); // 佣金提现
        record.setStatus(0); // 待处理
        record.setRemark("提现申请");
        
        commissionRecordMapper.insert(record);
        
        // 更新团长可提现金额
        leader.setAvailableCommission(leader.getAvailableCommission().subtract(dto.getAmount()));
        leaderMapper.updateById(leader);
        
        log.info("佣金提现申请成功: recordId={}", record.getId());
        return record.getId();
    }

    /**
     * 结算佣金
     * 将待结算佣金转为可提现
     *
     * @param recordId 佣金记录ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void settle(Long recordId) {
        log.info("结算佣金: recordId={}", recordId);
        
        CommissionRecord record = commissionRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("佣金记录不存在");
        }
        
        if (record.getStatus() != 0) {
            throw new BusinessException("佣金记录状态不是待结算");
        }
        
        // 更新记录状态
        record.setStatus(1); // 已结算
        commissionRecordMapper.updateById(record);
        
        // 更新团长佣金
        Leader leader = leaderMapper.selectById(record.getLeaderId());
        if (leader != null) {
            leader.setTotalCommission(leader.getTotalCommission().add(record.getCommissionAmount()));
            leader.setAvailableCommission(leader.getAvailableCommission().add(record.getCommissionAmount()));
            leaderMapper.updateById(leader);
        }
        
        log.info("佣金结算成功: recordId={}", recordId);
    }

    /**
     * 分页查询佣金记录
     *
     * @param leaderId 团长ID
     * @param type     类型
     * @param current  当前页
     * @param size     每页大小
     * @return 分页结果
     */
    @Override
    public PageResult<CommissionRecordVO> page(Long leaderId, Integer type, Long current, Long size) {
        LambdaQueryWrapper<CommissionRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(leaderId != null, CommissionRecord::getLeaderId, leaderId)
               .eq(type != null, CommissionRecord::getType, type)
               .orderByDesc(CommissionRecord::getCreateTime);
        
        Page<CommissionRecord> page = new Page<>(current, size);
        Page<CommissionRecord> result = commissionRecordMapper.selectPage(page, wrapper);
        
        List<CommissionRecordVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(result.getCurrent(), result.getSize(), result.getTotal(), voList);
    }

    /**
     * 获取团长佣金统计
     *
     * @param leaderId 团长ID
     * @return 佣金统计信息
     */
    @Override
    public CommissionStatVO getStatistics(Long leaderId) {
        Leader leader = leaderMapper.selectById(leaderId);
        if (leader == null) {
            throw new BusinessException(ResultCode.LEADER_NOT_FOUND);
        }
        
        // 查询待结算佣金
        LambdaQueryWrapper<CommissionRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommissionRecord::getLeaderId, leaderId)
               .eq(CommissionRecord::getType, 1)
               .eq(CommissionRecord::getStatus, 0);
        
        List<CommissionRecord> pendingRecords = commissionRecordMapper.selectList(wrapper);
        BigDecimal pendingCommission = pendingRecords.stream()
                .map(CommissionRecord::getCommissionAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return new CommissionStatVO(
                leader.getTotalCommission(),
                leader.getAvailableCommission(),
                leader.getWithdrawnCommission(),
                pendingCommission
        );
    }

    /**
     * 将实体转换为VO
     *
     * @param record 佣金记录实体
     * @return 佣金记录VO
     */
    private CommissionRecordVO convertToVO(CommissionRecord record) {
        CommissionRecordVO vo = new CommissionRecordVO();
        BeanUtils.copyProperties(record, vo);
        
        // 设置类型描述
        vo.setTypeDesc(record.getType() == 1 ? "佣金收入" : "佣金提现");
        
        // 设置状态描述
        vo.setStatusDesc(getStatusDesc(record.getStatus(), record.getType()));
        
        // 获取团长姓名
        Leader leader = leaderMapper.selectById(record.getLeaderId());
        if (leader != null) {
            vo.setLeaderName(leader.getName());
        }
        
        return vo;
    }

    /**
     * 批量结算佣金
     * 将所有待结算的佣金记录进行结算
     *
     * @return 结算的记录数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchSettle() {
        log.info("开始批量结算佣金...");
        
        LambdaQueryWrapper<CommissionRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommissionRecord::getType, 1)
               .eq(CommissionRecord::getStatus, 0);
        
        List<CommissionRecord> pendingRecords = commissionRecordMapper.selectList(wrapper);
        int count = 0;
        
        for (CommissionRecord record : pendingRecords) {
            try {
                settle(record.getId());
                count++;
            } catch (Exception e) {
                log.error("结算佣金记录失败: recordId={}", record.getId(), e);
            }
        }
        
        log.info("批量结算佣金完成，共结算{}条记录", count);
        return count;
    }

    /**
     * 按团长批量结算佣金
     *
     * @param leaderId 团长ID
     * @return 结算的记录数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchSettleByLeader(Long leaderId) {
        log.info("开始按团长批量结算佣金: leaderId={}", leaderId);
        
        LambdaQueryWrapper<CommissionRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommissionRecord::getLeaderId, leaderId)
               .eq(CommissionRecord::getType, 1)
               .eq(CommissionRecord::getStatus, 0);
        
        List<CommissionRecord> pendingRecords = commissionRecordMapper.selectList(wrapper);
        int count = 0;
        
        for (CommissionRecord record : pendingRecords) {
            try {
                settle(record.getId());
                count++;
            } catch (Exception e) {
                log.error("结算佣金记录失败: recordId={}", record.getId(), e);
            }
        }
        
        log.info("按团长批量结算佣金完成: leaderId={}, 共结算{}条记录", leaderId, count);
        return count;
    }

    /**
     * 升级团长佣金等级
     * 根据累计销售额自动升级佣金比例
     *
     * @param leaderId 团长ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void upgradeCommissionLevel(Long leaderId) {
        log.info("检查团长佣金等级升级: leaderId={}", leaderId);
        
        Leader leader = leaderMapper.selectById(leaderId);
        if (leader == null) {
            throw new BusinessException(ResultCode.LEADER_NOT_FOUND);
        }
        
        // 计算累计销售额
        LambdaQueryWrapper<CommissionRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommissionRecord::getLeaderId, leaderId)
               .eq(CommissionRecord::getType, 1);
        
        List<CommissionRecord> records = commissionRecordMapper.selectList(wrapper);
        BigDecimal totalSales = records.stream()
                .map(CommissionRecord::getOrderAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // 根据累计销售额确定佣金等级（使用Nacos动态配置）
        BigDecimal newRate = determineCommissionRate(totalSales);
        
        // 只升不降
        if (newRate.compareTo(leader.getCommissionRate()) > 0) {
            leader.setCommissionRate(newRate);
            leaderMapper.updateById(leader);
            log.info("团长佣金等级升级成功: leaderId={}, newRate={}", leaderId, newRate);
        }
    }

    /**
     * 批量升级所有团长佣金等级
     *
     * @return 升级的团长数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchUpgradeCommissionLevel() {
        log.info("开始批量升级团长佣金等级...");
        
        // 查询所有审核通过的团长
        LambdaQueryWrapper<Leader> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Leader::getStatus, 1);
        
        List<Leader> leaders = leaderMapper.selectList(wrapper);
        int count = 0;
        
        for (Leader leader : leaders) {
            try {
                BigDecimal oldRate = leader.getCommissionRate();
                upgradeCommissionLevel(leader.getId());
                
                // 重新查询判断是否升级
                Leader updated = leaderMapper.selectById(leader.getId());
                if (updated.getCommissionRate().compareTo(oldRate) > 0) {
                    count++;
                }
            } catch (Exception e) {
                log.error("升级团长佣金等级失败: leaderId={}", leader.getId(), e);
            }
        }
        
        log.info("批量升级团长佣金等级完成，共升级{}位团长", count);
        return count;
    }

    /**
     * 根据累计销售额确定佣金比例
     *
     * @param totalSales 累计销售额
     * @return 佣金比例
     */
    private BigDecimal determineCommissionRate(BigDecimal totalSales) {
        // 超级团长：累计销售额 >= 100000
        if (totalSales.compareTo(new BigDecimal("100000")) >= 0) {
            return commissionConfig.getSuperRate();
        }
        // VIP团长：累计销售额 >= 50000
        if (totalSales.compareTo(new BigDecimal("50000")) >= 0) {
            return commissionConfig.getVipRate();
        }
        // 普通团长
        return commissionConfig.getDefaultRate();
    }

    /**
     * 获取状态描述
     *
     * @param status 状态码
     * @param type   类型
     * @return 状态描述
     */
    private String getStatusDesc(Integer status, Integer type) {
        if (type == 1) {
            // 佣金收入
            return switch (status) {
                case 0 -> "待结算";
                case 1 -> "已结算";
                default -> "未知";
            };
        } else {
            // 佣金提现
            return switch (status) {
                case 0 -> "待处理";
                case 2 -> "已提现";
                case 3 -> "提现失败";
                default -> "未知";
            };
        }
    }
}
