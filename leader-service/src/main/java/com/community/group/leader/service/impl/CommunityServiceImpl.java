package com.community.group.leader.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.group.common.exception.BusinessException;
import com.community.group.common.result.PageResult;
import com.community.group.common.result.ResultCode;
import com.community.group.leader.dto.CommunityDTO;
import com.community.group.leader.entity.Community;
import com.community.group.leader.entity.Leader;
import com.community.group.leader.mapper.CommunityMapper;
import com.community.group.leader.mapper.LeaderMapper;
import com.community.group.leader.service.CommunityService;
import com.community.group.leader.vo.CommunityVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 社区服务实现类
 * 实现社区的增删改查功能
 *
 * @author community-group
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommunityServiceImpl implements CommunityService {

    private final CommunityMapper communityMapper;
    private final LeaderMapper leaderMapper;

    /**
     * 创建社区
     *
     * @param dto 社区参数
     * @return 社区ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(CommunityDTO dto) {
        log.info("创建社区: name={}", dto.getName());
        
        // 检查社区名称是否已存在
        Community exist = communityMapper.selectOne(
                new LambdaQueryWrapper<Community>().eq(Community::getName, dto.getName())
        );
        if (exist != null) {
            throw new BusinessException(ResultCode.COMMUNITY_ALREADY_EXISTS);
        }
        
        Community community = new Community();
        BeanUtils.copyProperties(dto, community);
        community.setStatus(1); // 默认启用
        
        communityMapper.insert(community);
        log.info("创建社区成功: communityId={}", community.getId());
        
        return community.getId();
    }

    /**
     * 更新社区
     *
     * @param dto 社区参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(CommunityDTO dto) {
        log.info("更新社区: id={}", dto.getId());
        
        Community community = communityMapper.selectById(dto.getId());
        if (community == null) {
            throw new BusinessException(ResultCode.COMMUNITY_NOT_FOUND);
        }
        
        BeanUtils.copyProperties(dto, community);
        communityMapper.updateById(community);
        
        log.info("更新社区成功: communityId={}", dto.getId());
    }

    /**
     * 根据ID获取社区信息
     *
     * @param id 社区ID
     * @return 社区信息
     */
    @Override
    public CommunityVO getById(Long id) {
        Community community = communityMapper.selectById(id);
        if (community == null) {
            throw new BusinessException(ResultCode.COMMUNITY_NOT_FOUND);
        }
        return convertToVO(community);
    }

    /**
     * 分页查询社区列表
     *
     * @param name    社区名称
     * @param city    城市
     * @param current 当前页
     * @param size    每页大小
     * @return 分页结果
     */
    @Override
    public PageResult<CommunityVO> page(String name, String city, Long current, Long size) {
        LambdaQueryWrapper<Community> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(name), Community::getName, name)
               .eq(StringUtils.hasText(city), Community::getCity, city)
               .orderByDesc(Community::getCreateTime);
        
        Page<Community> page = new Page<>(current, size);
        Page<Community> result = communityMapper.selectPage(page, wrapper);
        
        List<CommunityVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(result.getCurrent(), result.getSize(), result.getTotal(), voList);
    }

    /**
     * 获取所有启用的社区列表
     *
     * @return 社区列表
     */
    @Override
    public List<CommunityVO> listEnabled() {
        List<Community> list = communityMapper.selectList(
                new LambdaQueryWrapper<Community>()
                        .eq(Community::getStatus, 1)
                        .orderByDesc(Community::getCreateTime)
        );
        return list.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    /**
     * 更新社区状态
     *
     * @param id     社区ID
     * @param status 状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        Community community = communityMapper.selectById(id);
        if (community == null) {
            throw new BusinessException(ResultCode.COMMUNITY_NOT_FOUND);
        }
        community.setStatus(status);
        communityMapper.updateById(community);
        log.info("更新社区状态: communityId={}, status={}", id, status);
    }

    /**
     * 删除社区
     *
     * @param id 社区ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Community community = communityMapper.selectById(id);
        if (community == null) {
            throw new BusinessException(ResultCode.COMMUNITY_NOT_FOUND);
        }
        communityMapper.deleteById(id);
        log.info("删除社区: communityId={}", id);
    }

    /**
     * 绑定团长
     *
     * @param communityId 社区ID
     * @param leaderId    团长ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindLeader(Long communityId, Long leaderId) {
        Community community = communityMapper.selectById(communityId);
        if (community == null) {
            throw new BusinessException(ResultCode.COMMUNITY_NOT_FOUND);
        }
        
        Leader leader = leaderMapper.selectById(leaderId);
        if (leader == null) {
            throw new BusinessException(ResultCode.LEADER_NOT_FOUND);
        }
        
        community.setLeaderId(leaderId);
        communityMapper.updateById(community);
        
        leader.setCommunityId(communityId);
        leaderMapper.updateById(leader);
        
        log.info("绑定团长: communityId={}, leaderId={}", communityId, leaderId);
    }

    /**
     * 将实体转换为VO
     *
     * @param community 社区实体
     * @return 社区VO
     */
    private CommunityVO convertToVO(Community community) {
        CommunityVO vo = new CommunityVO();
        BeanUtils.copyProperties(community, vo);
        
        // 设置完整地址
        vo.setFullAddress(community.getProvince() + community.getCity() + 
                community.getDistrict() + community.getAddress());
        
        // 设置状态描述
        vo.setStatusDesc(community.getStatus() == 1 ? "启用" : "禁用");
        
        // 获取团长姓名
        if (community.getLeaderId() != null) {
            Leader leader = leaderMapper.selectById(community.getLeaderId());
            if (leader != null) {
                vo.setLeaderName(leader.getName());
            }
        }
        
        return vo;
    }
}
