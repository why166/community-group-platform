import request from './request'

/**
 * 团长管理API
 * 提供团长相关的接口调用
 */

/**
 * 分页查询团长列表
 * @param {Object} params 查询参数
 */
export function getLeaderPage(params) {
  return request({
    url: '/api/leader/page',
    method: 'post',
    data: params
  })
}

/**
 * 获取团长详情
 * @param {Number} id 团长ID
 */
export function getLeaderById(id) {
  return request({
    url: `/api/leader/${id}`,
    method: 'get'
  })
}

/**
 * 团长入驻申请
 * @param {Object} data 申请数据
 */
export function applyLeader(data) {
  return request({
    url: '/api/leader/apply',
    method: 'post',
    data
  })
}

/**
 * 团长审核
 * @param {Object} data 审核数据
 */
export function auditLeader(data) {
  return request({
    url: '/api/leader/audit',
    method: 'post',
    data
  })
}

/**
 * 更新团长状态
 * @param {Number} id 团长ID
 * @param {Number} status 状态
 */
export function updateLeaderStatus(id, status) {
  return request({
    url: `/api/leader/${id}/status/${status}`,
    method: 'put'
  })
}

/**
 * 更新团长佣金比例
 * @param {Number} id 团长ID
 * @param {Number} commissionRate 佣金比例
 */
export function updateCommissionRate(id, commissionRate) {
  return request({
    url: `/api/leader/${id}/commission-rate`,
    method: 'put',
    params: { commissionRate }
  })
}

/**
 * 删除团长
 * @param {Number} id 团长ID
 */
export function deleteLeader(id) {
  return request({
    url: `/api/leader/${id}`,
    method: 'delete'
  })
}

/**
 * 分页查询佣金记录
 * @param {Object} params 查询参数
 */
export function getCommissionPage(params) {
  return request({
    url: '/api/commission/page',
    method: 'get',
    params
  })
}

/**
 * 获取团长佣金统计
 * @param {Number} leaderId 团长ID
 */
export function getCommissionStatistics(leaderId) {
  return request({
    url: `/api/commission/statistics/${leaderId}`,
    method: 'get'
  })
}

/**
 * 结算佣金
 * @param {Number} recordId 佣金记录ID
 */
export function settleCommission(recordId) {
  return request({
    url: `/api/commission/settle/${recordId}`,
    method: 'post'
  })
}

/**
 * 批量结算佣金
 */
export function batchSettleCommission() {
  return request({
    url: '/api/commission/batch-settle',
    method: 'post'
  })
}

/**
 * 按团长批量结算佣金
 * @param {Number} leaderId 团长ID
 */
export function batchSettleByLeader(leaderId) {
  return request({
    url: `/api/commission/batch-settle/${leaderId}`,
    method: 'post'
  })
}

/**
 * 升级团长佣金等级
 * @param {Number} leaderId 团长ID
 */
export function upgradeCommissionLevel(leaderId) {
  return request({
    url: `/api/commission/upgrade-level/${leaderId}`,
    method: 'post'
  })
}

/**
 * 批量升级团长等级
 */
export function batchUpgradeCommissionLevel() {
  return request({
    url: '/api/commission/batch-upgrade-level',
    method: 'post'
  })
}

/**
 * 获取佣金配置
 */
export function getCommissionConfig() {
  return request({
    url: '/api/commission/config',
    method: 'get'
  })
}
