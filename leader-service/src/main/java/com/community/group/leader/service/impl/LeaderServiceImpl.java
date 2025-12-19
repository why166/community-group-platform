package com.community.group.leader.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.group.common.exception.BusinessException;
import com.community.group.common.result.PageResult;
import com.community.group.common.result.ResultCode;
import com.community.group.leader.dto.LeaderApplyDTO;
import com.community.group.leader.dto.LeaderAuditDTO;
import com.community.group.leader.dto.LeaderQueryDTO;
import com.community.group.leader.entity.Community;
import com.community.group.leader.entity.Leader;
import com.community.group.leader.mapper.CommunityMapper;
import com.community.group.leader.mapper.LeaderMapper;
import com.community.group.leader.service.LeaderService;
import com.community.group.leader.vo.LeaderVO;
import com.community.group.leader.config.CommissionConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 团长服务实现类
 * 实现团长入驻、审核、查询等功能
 *
 * @author community-group
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LeaderServiceImpl implements LeaderService {

    private final LeaderMapper leaderMapper;
    private final CommunityMapper communityMapper;
    private final CommissionConfig commissionConfig;

    /**
     * 团长入驻申请
     * 校验手机号是否已注册，创建团长记录
     *
     * @param dto 入驻申请参数
     * @return 团长ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long apply(LeaderApplyDTO dto) {
        log.info("团长入驻申请: phone={}", dto.getPhone());
        
        // 校验手机号是否已注册
        Leader existLeader = leaderMapper.selectOne(
                new LambdaQueryWrapper<Leader>().eq(Leader::getPhone, dto.getPhone())
        );
        if (existLeader != null) {
            throw new BusinessException(ResultCode.LEADER_ALREADY_EXISTS);
        }
        
        // 创建团长记录
        Leader leader = new Leader();
        BeanUtils.copyProperties(dto, leader);
        leader.setStatus(0); // 待审核
        leader.setCommissionRate(commissionConfig.getDefaultRate()); // 使用Nacos动态配置的默认佣金比例
        leader.setTotalCommission(BigDecimal.ZERO);
        leader.setAvailableCommission(BigDecimal.ZERO);
        leader.setWithdrawnCommission(BigDecimal.ZERO);
        
        leaderMapper.insert(leader);
        log.info("团长入驻申请成功: leaderId={}", leader.getId());
        
        return leader.getId();
    }

    /**
     * 团长审核
     * 更新团长审核状态，通过后关联社区
     *
     * @param dto 审核参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(LeaderAuditDTO dto) {
        log.info("团长审核: leaderId={}, status={}", dto.getLeaderId(), dto.getStatus());
        
        Leader leader = leaderMapper.selectById(dto.getLeaderId());
        if (leader == null) {
            throw new BusinessException(ResultCode.LEADER_NOT_FOUND);
        }
        
        // 只有待审核状态才能审核
        if (leader.getStatus() != 0) {
            throw new BusinessException(ResultCode.LEADER_STATUS_ERROR, "团长状态不是待审核");
        }
        
        leader.setStatus(dto.getStatus());
        leader.setAuditRemark(dto.getAuditRemark());
        leaderMapper.updateById(leader);
        
        // 审核通过后，更新社区的团长信息
        if (dto.getStatus() == 1 && leader.getCommunityId() != null) {
            Community community = communityMapper.selectById(leader.getCommunityId());
            if (community != null) {
                community.setLeaderId(leader.getId());
                communityMapper.updateById(community);
            }
        }
        
        log.info("团长审核完成: leaderId={}", dto.getLeaderId());
    }

    /**
     * 根据ID获取团长信息
     *
     * @param id 团长ID
     * @return 团长信息
     */
    @Override
    public LeaderVO getById(Long id) {
        Leader leader = leaderMapper.selectById(id);
        if (leader == null) {
            throw new BusinessException(ResultCode.LEADER_NOT_FOUND);
        }
        return convertToVO(leader);
    }

    /**
     * 根据手机号获取团长信息
     *
     * @param phone 手机号
     * @return 团长信息
     */
    @Override
    public LeaderVO getByPhone(String phone) {
        Leader leader = leaderMapper.selectOne(
                new LambdaQueryWrapper<Leader>().eq(Leader::getPhone, phone)
        );
        if (leader == null) {
            throw new BusinessException(ResultCode.LEADER_NOT_FOUND);
        }
        return convertToVO(leader);
    }

    /**
     * 分页查询团长列表
     *
     * @param dto 查询参数
     * @return 分页结果
     */
    @Override
    public PageResult<LeaderVO> page(LeaderQueryDTO dto) {
        // 构建查询条件
        LambdaQueryWrapper<Leader> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(dto.getName()), Leader::getName, dto.getName())
               .eq(StringUtils.hasText(dto.getPhone()), Leader::getPhone, dto.getPhone())
               .eq(dto.getCommunityId() != null, Leader::getCommunityId, dto.getCommunityId())
               .eq(dto.getStatus() != null, Leader::getStatus, dto.getStatus())
               .orderByDesc(Leader::getCreateTime);
        
        // 分页查询
        Page<Leader> page = new Page<>(dto.getCurrent(), dto.getSize());
        Page<Leader> result = leaderMapper.selectPage(page, wrapper);
        
        // 转换为VO
        List<LeaderVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(result.getCurrent(), result.getSize(), result.getTotal(), voList);
    }

    /**
     * 更新团长状态
     *
     * @param id     团长ID
     * @param status 状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        Leader leader = leaderMapper.selectById(id);
        if (leader == null) {
            throw new BusinessException(ResultCode.LEADER_NOT_FOUND);
        }
        leader.setStatus(status);
        leaderMapper.updateById(leader);
        log.info("更新团长状态: leaderId={}, status={}", id, status);
    }

    /**
     * 更新团长佣金比例
     *
     * @param id             团长ID
     * @param commissionRate 佣金比例
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCommissionRate(Long id, BigDecimal commissionRate) {
        Leader leader = leaderMapper.selectById(id);
        if (leader == null) {
            throw new BusinessException(ResultCode.LEADER_NOT_FOUND);
        }
        leader.setCommissionRate(commissionRate);
        leaderMapper.updateById(leader);
        log.info("更新团长佣金比例: leaderId={}, rate={}", id, commissionRate);
    }

    /**
     * 删除团长
     *
     * @param id 团长ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Leader leader = leaderMapper.selectById(id);
        if (leader == null) {
            throw new BusinessException(ResultCode.LEADER_NOT_FOUND);
        }
        leaderMapper.deleteById(id);
        log.info("删除团长: leaderId={}", id);
    }

    /**
     * 将实体转换为VO
     *
     * @param leader 团长实体
     * @return 团长VO
     */
    private LeaderVO convertToVO(Leader leader) {
        LeaderVO vo = new LeaderVO();
        BeanUtils.copyProperties(leader, vo);
        
        // 身份证脱敏
        if (StringUtils.hasText(leader.getIdCard()) && leader.getIdCard().length() > 10) {
            String idCard = leader.getIdCard();
            vo.setIdCard(idCard.substring(0, 6) + "********" + idCard.substring(14));
        }
        
        // 设置状态描述
        vo.setStatusDesc(getStatusDesc(leader.getStatus()));
        
        // 获取社区名称
        if (leader.getCommunityId() != null) {
            Community community = communityMapper.selectById(leader.getCommunityId());
            if (community != null) {
                vo.setCommunityName(community.getName());
            }
        }
        
        return vo;
    }

    /**
     * 获取状态描述
     *
     * @param status 状态码
     * @return 状态描述
     */
    private String getStatusDesc(Integer status) {
        return switch (status) {
            case 0 -> "待审核";
            case 1 -> "审核通过";
            case 2 -> "审核拒绝";
            case 3 -> "已禁用";
            default -> "未知";
        };
    }
}
