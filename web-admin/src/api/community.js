import request from './request'

/**
 * 社区管理API
 * 提供社区相关的接口调用
 */

/**
 * 分页查询社区列表
 * @param {Object} params 查询参数
 */
export function getCommunityPage(params) {
  return request({
    url: '/api/community/page',
    method: 'get',
    params
  })
}

/**
 * 获取社区详情
 * @param {Number} id 社区ID
 */
export function getCommunityById(id) {
  return request({
    url: `/api/community/${id}`,
    method: 'get'
  })
}

/**
 * 获取启用的社区列表
 */
export function getEnabledCommunities() {
  return request({
    url: '/api/community/list/enabled',
    method: 'get'
  })
}

/**
 * 创建社区
 * @param {Object} data 社区数据
 */
export function createCommunity(data) {
  return request({
    url: '/api/community',
    method: 'post',
    data
  })
}

/**
 * 更新社区
 * @param {Object} data 社区数据
 */
export function updateCommunity(data) {
  return request({
    url: '/api/community',
    method: 'put',
    data
  })
}

/**
 * 更新社区状态
 * @param {Number} id 社区ID
 * @param {Number} status 状态
 */
export function updateCommunityStatus(id, status) {
  return request({
    url: `/api/community/${id}/status/${status}`,
    method: 'put'
  })
}

/**
 * 删除社区
 * @param {Number} id 社区ID
 */
export function deleteCommunity(id) {
  return request({
    url: `/api/community/${id}`,
    method: 'delete'
  })
}

/**
 * 绑定团长
 * @param {Number} communityId 社区ID
 * @param {Number} leaderId 团长ID
 */
export function bindLeader(communityId, leaderId) {
  return request({
    url: `/api/community/${communityId}/bind-leader/${leaderId}`,
    method: 'put'
  })
}
