import request from './request'

/**
 * 拼团管理API
 * 提供拼团相关的接口调用
 */

/**
 * 分页查询拼团列表
 * @param {Object} params 查询参数
 */
export function getGroupPage(params) {
  return request({
    url: '/api/group/page',
    method: 'get',
    params
  })
}

/**
 * 获取拼团详情
 * @param {Number} id 拼团ID
 */
export function getGroupById(id) {
  return request({
    url: `/api/group/${id}`,
    method: 'get'
  })
}

/**
 * 获取用户拼团列表
 * @param {Number} userId 用户ID
 * @param {Number} status 状态
 */
export function getUserGroups(userId, status) {
  return request({
    url: `/api/group/user/${userId}`,
    method: 'get',
    params: { status }
  })
}

/**
 * 获取可参与的拼团
 * @param {Number} productId 商品ID
 * @param {Number} communityId 社区ID
 * @param {Number} limit 数量限制
 */
export function getAvailableGroups(productId, communityId, limit = 5) {
  return request({
    url: '/api/group/available',
    method: 'get',
    params: { productId, communityId, limit }
  })
}

/**
 * 创建拼团
 * @param {Object} data 拼团数据
 */
export function createGroup(data) {
  return request({
    url: '/api/group/create',
    method: 'post',
    data
  })
}

/**
 * 参与拼团
 * @param {Object} data 参与数据
 */
export function joinGroup(data) {
  return request({
    url: '/api/group/join',
    method: 'post',
    data
  })
}

/**
 * 取消拼团
 * @param {Number} groupId 拼团ID
 * @param {Number} userId 用户ID
 */
export function cancelGroup(groupId, userId) {
  return request({
    url: `/api/group/${groupId}/cancel`,
    method: 'post',
    params: { userId }
  })
}

/**
 * 处理过期拼团
 */
export function handleExpiredGroups() {
  return request({
    url: '/api/group/handle-expired',
    method: 'post'
  })
}
