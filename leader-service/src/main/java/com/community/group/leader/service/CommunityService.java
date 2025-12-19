package com.community.group.leader.service;

import com.community.group.common.result.PageResult;
import com.community.group.leader.dto.CommunityDTO;
import com.community.group.leader.vo.CommunityVO;

import java.util.List;

/**
 * 社区服务接口
 * 提供社区的增删改查功能
 *
 * @author community-group
 * @since 1.0.0
 */
public interface CommunityService {

    /**
     * 创建社区
     *
     * @param dto 社区参数
     * @return 社区ID
     */
    Long create(CommunityDTO dto);

    /**
     * 更新社区
     *
     * @param dto 社区参数
     */
    void update(CommunityDTO dto);

    /**
     * 根据ID获取社区信息
     *
     * @param id 社区ID
     * @return 社区信息
     */
    CommunityVO getById(Long id);

    /**
     * 分页查询社区列表
     *
     * @param name    社区名称（模糊查询）
     * @param city    城市
     * @param current 当前页
     * @param size    每页大小
     * @return 分页结果
     */
    PageResult<CommunityVO> page(String name, String city, Long current, Long size);

    /**
     * 获取所有启用的社区列表
     *
     * @return 社区列表
     */
    List<CommunityVO> listEnabled();

    /**
     * 更新社区状态
     *
     * @param id     社区ID
     * @param status 状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 删除社区
     *
     * @param id 社区ID
     */
    void delete(Long id);

    /**
     * 绑定团长
     *
     * @param communityId 社区ID
     * @param leaderId    团长ID
     */
    void bindLeader(Long communityId, Long leaderId);
}
