package com.community.group.groupbuy.service;

import com.community.group.common.result.PageResult;
import com.community.group.groupbuy.dto.GroupBuyCreateDTO;
import com.community.group.groupbuy.dto.GroupBuyJoinDTO;
import com.community.group.groupbuy.vo.GroupBuyVO;

import java.util.List;

/**
 * 拼团服务接口
 * 提供拼团创建、参与、查询等功能
 *
 * @author community-group
 * @since 1.0.0
 */
public interface GroupBuyService {

    /**
     * 创建拼团
     *
     * @param dto 创建拼团参数
     * @return 拼团ID
     */
    Long create(GroupBuyCreateDTO dto);

    /**
     * 参与拼团
     *
     * @param dto 参与拼团参数
     * @return 成员ID
     */
    Long join(GroupBuyJoinDTO dto);

    /**
     * 根据ID获取拼团详情
     *
     * @param id 拼团ID
     * @return 拼团详情
     */
    GroupBuyVO getById(Long id);

    /**
     * 根据拼团编号获取拼团详情
     *
     * @param groupNo 拼团编号
     * @return 拼团详情
     */
    GroupBuyVO getByGroupNo(String groupNo);

    /**
     * 分页查询拼团列表
     *
     * @param productId   商品ID
     * @param communityId 社区ID
     * @param status      状态
     * @param current     当前页
     * @param size        每页大小
     * @return 分页结果
     */
    PageResult<GroupBuyVO> page(Long productId, Long communityId, Integer status, Long current, Long size);

    /**
     * 获取用户参与的拼团列表
     *
     * @param userId 用户ID
     * @param status 状态
     * @return 拼团列表
     */
    List<GroupBuyVO> listByUser(Long userId, Integer status);

    /**
     * 获取可参与的拼团列表（匹配拼团）
     *
     * @param productId   商品ID
     * @param communityId 社区ID
     * @param limit       数量限制
     * @return 拼团列表
     */
    List<GroupBuyVO> listAvailable(Long productId, Long communityId, Integer limit);

    /**
     * 取消拼团
     *
     * @param groupId 拼团ID
     * @param userId  用户ID
     */
    void cancel(Long groupId, Long userId);

    /**
     * 处理拼团成功
     *
     * @param groupId 拼团ID
     */
    void handleSuccess(Long groupId);

    /**
     * 处理拼团失效
     */
    void handleExpired();

    /**
     * 检查并更新拼团状态
     *
     * @param groupId 拼团ID
     */
    void checkAndUpdateStatus(Long groupId);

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
    Long autoMatch(Long productId, Long communityId, Long userId, String nickname, String avatar, Integer quantity);

    /**
     * 获取拼团统计信息
     *
     * @param communityId 社区ID
     * @return 统计信息
     */
    GroupStatVO getStatistics(Long communityId);

    /**
     * 拼团统计VO
     */
    record GroupStatVO(
            Long totalGroups,
            Long successGroups,
            Long failedGroups,
            Long ongoingGroups
    ) {}
}
