package com.community.group.groupbuy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.group.common.constant.RedisConstant;
import com.community.group.common.exception.BusinessException;
import com.community.group.common.result.PageResult;
import com.community.group.common.result.ResultCode;
import com.community.group.common.util.RedisUtil;
import com.community.group.groupbuy.dto.GroupBuyCreateDTO;
import com.community.group.groupbuy.dto.GroupBuyJoinDTO;
import com.community.group.groupbuy.entity.GroupBuy;
import com.community.group.groupbuy.entity.GroupMember;
import com.community.group.groupbuy.mapper.GroupBuyMapper;
import com.community.group.groupbuy.mapper.GroupMemberMapper;
import com.community.group.groupbuy.service.GroupBuyService;
import com.community.group.groupbuy.vo.GroupBuyVO;
import com.community.group.groupbuy.vo.GroupMemberVO;
import com.community.group.common.feign.ProductFeignClient;
import com.community.group.common.result.Result;
import cn.hutool.core.util.IdUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 拼团服务实现类
 * 实现拼团创建、参与、匹配、失效等功能
 * 使用Redisson分布式锁防止超卖
 *
 * @author community-group
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GroupBuyServiceImpl implements GroupBuyService {

    private final GroupBuyMapper groupBuyMapper;
    private final GroupMemberMapper groupMemberMapper;
    private final RedisUtil redisUtil;
    private final ProductFeignClient productFeignClient;
    private final RedissonClient redissonClient;

    /**
     * 创建拼团
     * 创建拼团并将团长加入成员列表
     *
     * @param dto 创建拼团参数
     * @return 拼团ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(GroupBuyCreateDTO dto) {
        log.info("创建拼团: productId={}, userId={}", dto.getProductId(), dto.getLeaderUserId());
        
        // 生成拼团编号
        String groupNo = "GB" + IdUtil.getSnowflakeNextIdStr();
        
        // 获取商品信息（从DTO获取，前端传入或通过Feign调用商品服务）
        String productName = dto.getProductName();
        String productImage = dto.getProductImage();
        BigDecimal groupPrice = dto.getGroupPrice();
        
        // 如果前端未传入商品信息，使用默认值（实际生产环境应通过Feign调用商品服务）
        if (productName == null || productName.isEmpty()) {
            productName = "商品-" + dto.getProductId();
        }
        if (groupPrice == null) {
            groupPrice = new BigDecimal("10.00");
        }
        
        // 创建拼团
        GroupBuy groupBuy = new GroupBuy();
        groupBuy.setGroupNo(groupNo);
        groupBuy.setProductId(dto.getProductId());
        groupBuy.setProductName(productName);
        groupBuy.setProductImage(productImage);
        groupBuy.setGroupPrice(groupPrice);
        groupBuy.setRequiredCount(dto.getRequiredCount());
        groupBuy.setCurrentCount(1); // 团长算一人
        groupBuy.setLeaderUserId(dto.getLeaderUserId());
        groupBuy.setCommunityId(dto.getCommunityId());
        groupBuy.setExpireTime(LocalDateTime.now().plusHours(dto.getValidHours()));
        groupBuy.setStatus(0); // 拼团中
        groupBuy.setType(dto.getType());
        
        groupBuyMapper.insert(groupBuy);
        
        // 获取团长信息
        String leaderNickname = dto.getLeaderNickname();
        String leaderAvatar = dto.getLeaderAvatar();
        if (leaderNickname == null || leaderNickname.isEmpty()) {
            leaderNickname = "团长-" + dto.getLeaderUserId();
        }
        
        // 将团长加入成员列表
        GroupMember leader = new GroupMember();
        leader.setGroupId(groupBuy.getId());
        leader.setUserId(dto.getLeaderUserId());
        leader.setNickname(leaderNickname);
        leader.setAvatar(leaderAvatar);
        leader.setQuantity(dto.getQuantity());
        leader.setPayAmount(groupPrice.multiply(new BigDecimal(dto.getQuantity())));
        leader.setIsLeader(1);
        leader.setStatus(0); // 待支付
        
        groupMemberMapper.insert(leader);
        
        // 缓存拼团信息到Redis
        String cacheKey = RedisConstant.GROUP_INFO_PREFIX + groupBuy.getId();
        redisUtil.set(cacheKey, groupBuy, RedisConstant.GROUP_EXPIRE_TIME);
        
        log.info("创建拼团成功: groupId={}, groupNo={}", groupBuy.getId(), groupNo);
        return groupBuy.getId();
    }

    /**
     * 参与拼团
     * 使用分布式锁防止超卖
     *
     * @param dto 参与拼团参数
     * @return 成员ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long join(GroupBuyJoinDTO dto) {
        log.info("参与拼团: groupId={}, userId={}", dto.getGroupId(), dto.getUserId());
        
        String lockKey = RedisConstant.GROUP_LOCK_PREFIX + dto.getGroupId();
        RLock lock = redissonClient.getLock(lockKey);
        
        try {
            // 获取分布式锁
            boolean locked = lock.tryLock(
                    RedisConstant.LOCK_WAIT_TIME,
                    RedisConstant.LOCK_LEASE_TIME,
                    TimeUnit.SECONDS
            );
            
            if (!locked) {
                throw new BusinessException(ResultCode.GROUP_JOIN_FAIL, "系统繁忙，请稍后重试");
            }
            
            // 查询拼团信息
            GroupBuy groupBuy = groupBuyMapper.selectById(dto.getGroupId());
            if (groupBuy == null) {
                throw new BusinessException(ResultCode.GROUP_NOT_FOUND);
            }
            
            // 校验拼团状态
            if (groupBuy.getStatus() != 0) {
                throw new BusinessException(ResultCode.GROUP_EXPIRED, "拼团已结束");
            }
            
            // 校验是否过期
            if (LocalDateTime.now().isAfter(groupBuy.getExpireTime())) {
                throw new BusinessException(ResultCode.GROUP_EXPIRED);
            }
            
            // 校验人数是否已满
            if (groupBuy.getCurrentCount() >= groupBuy.getRequiredCount()) {
                throw new BusinessException(ResultCode.GROUP_ALREADY_FULL);
            }
            
            // 校验是否已参与
            LambdaQueryWrapper<GroupMember> memberWrapper = new LambdaQueryWrapper<>();
            memberWrapper.eq(GroupMember::getGroupId, dto.getGroupId())
                        .eq(GroupMember::getUserId, dto.getUserId());
            GroupMember existMember = groupMemberMapper.selectOne(memberWrapper);
            if (existMember != null) {
                throw new BusinessException(ResultCode.GROUP_ALREADY_JOINED);
            }
            
            // 添加成员
            GroupMember member = new GroupMember();
            member.setGroupId(dto.getGroupId());
            member.setUserId(dto.getUserId());
            member.setNickname(dto.getNickname());
            member.setAvatar(dto.getAvatar());
            member.setQuantity(dto.getQuantity());
            member.setPayAmount(groupBuy.getGroupPrice().multiply(new BigDecimal(dto.getQuantity())));
            member.setIsLeader(0);
            member.setStatus(0); // 待支付
            
            groupMemberMapper.insert(member);
            
            // 更新拼团人数
            groupBuy.setCurrentCount(groupBuy.getCurrentCount() + 1);
            groupBuyMapper.updateById(groupBuy);
            
            // 检查是否成团
            if (groupBuy.getCurrentCount().equals(groupBuy.getRequiredCount())) {
                handleSuccess(groupBuy.getId());
            }
            
            // 更新Redis缓存
            String cacheKey = RedisConstant.GROUP_INFO_PREFIX + groupBuy.getId();
            redisUtil.set(cacheKey, groupBuy, RedisConstant.GROUP_EXPIRE_TIME);
            
            log.info("参与拼团成功: groupId={}, memberId={}", dto.getGroupId(), member.getId());
            return member.getId();
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException(ResultCode.GROUP_JOIN_FAIL, "参与拼团失败");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 根据ID获取拼团详情
     *
     * @param id 拼团ID
     * @return 拼团详情
     */
    @Override
    public GroupBuyVO getById(Long id) {
        GroupBuy groupBuy = groupBuyMapper.selectById(id);
        if (groupBuy == null) {
            throw new BusinessException(ResultCode.GROUP_NOT_FOUND);
        }
        return convertToVO(groupBuy);
    }

    /**
     * 根据拼团编号获取拼团详情
     *
     * @param groupNo 拼团编号
     * @return 拼团详情
     */
    @Override
    public GroupBuyVO getByGroupNo(String groupNo) {
        LambdaQueryWrapper<GroupBuy> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GroupBuy::getGroupNo, groupNo);
        GroupBuy groupBuy = groupBuyMapper.selectOne(wrapper);
        if (groupBuy == null) {
            throw new BusinessException(ResultCode.GROUP_NOT_FOUND);
        }
        return convertToVO(groupBuy);
    }

    /**
     * 分页查询拼团列表
     */
    @Override
    public PageResult<GroupBuyVO> page(Long productId, Long communityId, Integer status, 
                                        Long current, Long size) {
        LambdaQueryWrapper<GroupBuy> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(productId != null, GroupBuy::getProductId, productId)
               .eq(communityId != null, GroupBuy::getCommunityId, communityId)
               .eq(status != null, GroupBuy::getStatus, status)
               .orderByDesc(GroupBuy::getCreateTime);
        
        Page<GroupBuy> page = new Page<>(current, size);
        Page<GroupBuy> result = groupBuyMapper.selectPage(page, wrapper);
        
        List<GroupBuyVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(result.getCurrent(), result.getSize(), result.getTotal(), voList);
    }

    /**
     * 获取用户参与的拼团列表
     */
    @Override
    public List<GroupBuyVO> listByUser(Long userId, Integer status) {
        // 查询用户参与的拼团ID
        LambdaQueryWrapper<GroupMember> memberWrapper = new LambdaQueryWrapper<>();
        memberWrapper.eq(GroupMember::getUserId, userId);
        List<GroupMember> members = groupMemberMapper.selectList(memberWrapper);
        
        if (members.isEmpty()) {
            return List.of();
        }
        
        List<Long> groupIds = members.stream()
                .map(GroupMember::getGroupId)
                .collect(Collectors.toList());
        
        LambdaQueryWrapper<GroupBuy> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(GroupBuy::getId, groupIds)
               .eq(status != null, GroupBuy::getStatus, status)
               .orderByDesc(GroupBuy::getCreateTime);
        
        List<GroupBuy> list = groupBuyMapper.selectList(wrapper);
        return list.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    /**
     * 获取可参与的拼团列表（匹配拼团）
     */
    @Override
    public List<GroupBuyVO> listAvailable(Long productId, Long communityId, Integer limit) {
        LambdaQueryWrapper<GroupBuy> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GroupBuy::getProductId, productId)
               .eq(communityId != null, GroupBuy::getCommunityId, communityId)
               .eq(GroupBuy::getStatus, 0) // 拼团中
               .gt(GroupBuy::getExpireTime, LocalDateTime.now()) // 未过期
               .orderByAsc(GroupBuy::getExpireTime) // 按过期时间排序
               .last("LIMIT " + limit);
        
        List<GroupBuy> list = groupBuyMapper.selectList(wrapper);
        return list.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    /**
     * 取消拼团
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long groupId, Long userId) {
        GroupBuy groupBuy = groupBuyMapper.selectById(groupId);
        if (groupBuy == null) {
            throw new BusinessException(ResultCode.GROUP_NOT_FOUND);
        }
        
        // 只有团长可以取消
        if (!groupBuy.getLeaderUserId().equals(userId)) {
            throw new BusinessException("只有团长可以取消拼团");
        }
        
        // 只有拼团中的可以取消
        if (groupBuy.getStatus() != 0) {
            throw new BusinessException("当前状态不可取消");
        }
        
        groupBuy.setStatus(3); // 已取消
        groupBuyMapper.updateById(groupBuy);
        
        // 清除缓存
        redisUtil.delete(RedisConstant.GROUP_INFO_PREFIX + groupId);
        
        log.info("取消拼团成功: groupId={}", groupId);
    }

    /**
     * 处理拼团成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleSuccess(Long groupId) {
        GroupBuy groupBuy = groupBuyMapper.selectById(groupId);
        if (groupBuy != null && groupBuy.getStatus() == 0) {
            groupBuy.setStatus(1); // 拼团成功
            groupBuyMapper.updateById(groupBuy);
            
            // 更新缓存
            redisUtil.delete(RedisConstant.GROUP_INFO_PREFIX + groupId);
            
            log.info("拼团成功: groupId={}", groupId);
        }
    }

    /**
     * 处理拼团失效
     * 定时任务调用，处理过期的拼团
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleExpired() {
        log.info("开始处理过期拼团...");
        
        LambdaQueryWrapper<GroupBuy> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GroupBuy::getStatus, 0) // 拼团中
               .lt(GroupBuy::getExpireTime, LocalDateTime.now()); // 已过期
        
        List<GroupBuy> expiredList = groupBuyMapper.selectList(wrapper);
        
        for (GroupBuy groupBuy : expiredList) {
            groupBuy.setStatus(2); // 拼团失败
            groupBuyMapper.updateById(groupBuy);
            
            // 清除缓存
            redisUtil.delete(RedisConstant.GROUP_INFO_PREFIX + groupBuy.getId());
            
            log.info("拼团失效: groupId={}", groupBuy.getId());
        }
        
        log.info("处理过期拼团完成，共处理{}个", expiredList.size());
    }

    /**
     * 检查并更新拼团状态
     */
    @Override
    public void checkAndUpdateStatus(Long groupId) {
        GroupBuy groupBuy = groupBuyMapper.selectById(groupId);
        if (groupBuy == null || groupBuy.getStatus() != 0) {
            return;
        }
        
        // 检查是否过期
        if (LocalDateTime.now().isAfter(groupBuy.getExpireTime())) {
            groupBuy.setStatus(2); // 拼团失败
            groupBuyMapper.updateById(groupBuy);
            redisUtil.delete(RedisConstant.GROUP_INFO_PREFIX + groupId);
        }
    }

    /**
     * 将实体转换为VO
     */
    private GroupBuyVO convertToVO(GroupBuy groupBuy) {
        GroupBuyVO vo = new GroupBuyVO();
        BeanUtils.copyProperties(groupBuy, vo);
        
        // 计算还差人数
        vo.setRemainCount(groupBuy.getRequiredCount() - groupBuy.getCurrentCount());
        
        // 计算剩余时间
        if (groupBuy.getExpireTime() != null) {
            Duration duration = Duration.between(LocalDateTime.now(), groupBuy.getExpireTime());
            vo.setRemainSeconds(Math.max(0, duration.getSeconds()));
        }
        
        // 设置状态描述
        vo.setStatusDesc(getStatusDesc(groupBuy.getStatus()));
        
        // 获取成员列表
        LambdaQueryWrapper<GroupMember> memberWrapper = new LambdaQueryWrapper<>();
        memberWrapper.eq(GroupMember::getGroupId, groupBuy.getId())
                    .orderByAsc(GroupMember::getCreateTime);
        List<GroupMember> members = groupMemberMapper.selectList(memberWrapper);
        
        List<GroupMemberVO> memberVOList = members.stream()
                .map(this::convertMemberToVO)
                .collect(Collectors.toList());
        vo.setMembers(memberVOList);
        
        return vo;
    }

    /**
     * 将成员实体转换为VO
     */
    private GroupMemberVO convertMemberToVO(GroupMember member) {
        GroupMemberVO vo = new GroupMemberVO();
        BeanUtils.copyProperties(member, vo);
        vo.setStatusDesc(getMemberStatusDesc(member.getStatus()));
        return vo;
    }

    /**
     * 获取拼团状态描述
     */
    private String getStatusDesc(Integer status) {
        return switch (status) {
            case 0 -> "拼团中";
            case 1 -> "拼团成功";
            case 2 -> "拼团失败";
            case 3 -> "已取消";
            default -> "未知";
        };
    }

    /**
     * 获取成员状态描述
     */
    private String getMemberStatusDesc(Integer status) {
        return switch (status) {
            case 0 -> "待支付";
            case 1 -> "已支付";
            case 2 -> "已退款";
            default -> "未知";
        };
    }

    /**
     * 自动匹配拼团
     * 为用户自动匹配一个合适的拼团，如果没有则创建新拼团
     *
     * @param productId   商品ID
     * @param communityId 社区ID
     * @param userId      用户ID
     * @param nickname    用户昵称
     * @param avatar      用户头像
     * @param quantity    购买数量
     * @return 拼团ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long autoMatch(Long productId, Long communityId, Long userId, 
                          String nickname, String avatar, Integer quantity) {
        log.info("自动匹配拼团: productId={}, userId={}", productId, userId);
        
        String lockKey = RedisConstant.GROUP_LOCK_PREFIX + "match:" + productId;
        RLock lock = redissonClient.getLock(lockKey);
        
        try {
            boolean locked = lock.tryLock(
                    RedisConstant.LOCK_WAIT_TIME,
                    RedisConstant.LOCK_LEASE_TIME,
                    TimeUnit.SECONDS
            );
            
            if (!locked) {
                throw new BusinessException(ResultCode.GROUP_JOIN_FAIL, "系统繁忙，请稍后重试");
            }
            
            // 查找可参与的拼团
            List<GroupBuyVO> availableGroups = listAvailable(productId, communityId, 10);
            
            for (GroupBuyVO group : availableGroups) {
                // 检查用户是否已参与该拼团
                LambdaQueryWrapper<GroupMember> memberWrapper = new LambdaQueryWrapper<>();
                memberWrapper.eq(GroupMember::getGroupId, group.getId())
                            .eq(GroupMember::getUserId, userId);
                GroupMember existMember = groupMemberMapper.selectOne(memberWrapper);
                
                if (existMember == null && group.getRemainCount() > 0) {
                    // 找到合适的拼团，加入
                    GroupBuyJoinDTO joinDTO = new GroupBuyJoinDTO();
                    joinDTO.setGroupId(group.getId());
                    joinDTO.setUserId(userId);
                    joinDTO.setNickname(nickname);
                    joinDTO.setAvatar(avatar);
                    joinDTO.setQuantity(quantity);
                    
                    try {
                        join(joinDTO);
                        log.info("自动匹配成功，加入现有拼团: groupId={}", group.getId());
                        return group.getId();
                    } catch (Exception e) {
                        log.warn("加入拼团失败，尝试下一个: groupId={}", group.getId());
                    }
                }
            }
            
            // 没有合适的拼团，创建新拼团
            // 从商品服务获取开团人数
            Integer groupSize = 2; // 默认2人成团
            try {
                Result<ProductFeignClient.ProductDTO> productResult = productFeignClient.getProduct(productId);
                if (productResult != null && productResult.isSuccess() && productResult.getData() != null) {
                    ProductFeignClient.ProductDTO product = productResult.getData();
                    if (product.groupSize() != null && product.groupSize() >= 2) {
                        groupSize = product.groupSize();
                    }
                }
            } catch (Exception e) {
                log.warn("获取商品开团人数失败，使用默认值: productId={}", productId, e);
            }
            
            GroupBuyCreateDTO createDTO = new GroupBuyCreateDTO();
            createDTO.setProductId(productId);
            createDTO.setCommunityId(communityId);
            createDTO.setLeaderUserId(userId);
            createDTO.setLeaderNickname(nickname);
            createDTO.setLeaderAvatar(avatar);
            createDTO.setQuantity(quantity);
            createDTO.setRequiredCount(groupSize); // 使用商品配置的开团人数
            createDTO.setValidHours(24); // 默认24小时有效
            createDTO.setType(0); // 普通拼团
            
            Long groupId = create(createDTO);
            log.info("自动匹配：创建新拼团: groupId={}", groupId);
            return groupId;
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException(ResultCode.GROUP_JOIN_FAIL, "自动匹配失败");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 获取拼团统计信息
     *
     * @param communityId 社区ID
     * @return 统计信息
     */
    @Override
    public GroupStatVO getStatistics(Long communityId) {
        LambdaQueryWrapper<GroupBuy> baseWrapper = new LambdaQueryWrapper<>();
        if (communityId != null) {
            baseWrapper.eq(GroupBuy::getCommunityId, communityId);
        }
        
        // 总拼团数
        Long totalGroups = groupBuyMapper.selectCount(baseWrapper);
        
        // 成功拼团数
        LambdaQueryWrapper<GroupBuy> successWrapper = new LambdaQueryWrapper<>();
        if (communityId != null) {
            successWrapper.eq(GroupBuy::getCommunityId, communityId);
        }
        successWrapper.eq(GroupBuy::getStatus, 1);
        Long successGroups = groupBuyMapper.selectCount(successWrapper);
        
        // 失败拼团数
        LambdaQueryWrapper<GroupBuy> failedWrapper = new LambdaQueryWrapper<>();
        if (communityId != null) {
            failedWrapper.eq(GroupBuy::getCommunityId, communityId);
        }
        failedWrapper.eq(GroupBuy::getStatus, 2);
        Long failedGroups = groupBuyMapper.selectCount(failedWrapper);
        
        // 进行中拼团数
        LambdaQueryWrapper<GroupBuy> ongoingWrapper = new LambdaQueryWrapper<>();
        if (communityId != null) {
            ongoingWrapper.eq(GroupBuy::getCommunityId, communityId);
        }
        ongoingWrapper.eq(GroupBuy::getStatus, 0);
        Long ongoingGroups = groupBuyMapper.selectCount(ongoingWrapper);
        
        return new GroupStatVO(totalGroups, successGroups, failedGroups, ongoingGroups);
    }
}
