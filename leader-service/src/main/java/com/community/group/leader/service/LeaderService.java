package com.community.group.leader.service;

import com.community.group.common.result.PageResult;
import com.community.group.leader.dto.LeaderApplyDTO;
import com.community.group.leader.dto.LeaderAuditDTO;
import com.community.group.leader.dto.LeaderQueryDTO;
import com.community.group.leader.vo.LeaderVO;

/**
 * 团长服务接口
 * 提供团长入驻、审核、查询等功能
 *
 * @author community-group
 * @since 1.0.0
 */
public interface LeaderService {

    /**
     * 团长入驻申请
     *
     * @param dto 入驻申请参数
     * @return 团长ID
     */
    Long apply(LeaderApplyDTO dto);

    /**
     * 团长审核
     *
     * @param dto 审核参数
     */
    void audit(LeaderAuditDTO dto);

    /**
     * 根据ID获取团长信息
     *
     * @param id 团长ID
     * @return 团长信息
     */
    LeaderVO getById(Long id);

    /**
     * 根据手机号获取团长信息
     *
     * @param phone 手机号
     * @return 团长信息
     */
    LeaderVO getByPhone(String phone);

    /**
     * 分页查询团长列表
     *
     * @param dto 查询参数
     * @return 分页结果
     */
    PageResult<LeaderVO> page(LeaderQueryDTO dto);

    /**
     * 更新团长状态
     *
     * @param id     团长ID
     * @param status 状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 更新团长佣金比例
     *
     * @param id             团长ID
     * @param commissionRate 佣金比例
     */
    void updateCommissionRate(Long id, java.math.BigDecimal commissionRate);

    /**
     * 删除团长
     *
     * @param id 团长ID
     */
    void delete(Long id);
}
