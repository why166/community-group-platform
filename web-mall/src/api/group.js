import request from './request'

// 获取拼团列表
export function getGroupList(params) {
  return request({
    url: '/group/page',
    method: 'get',
    params
  })
}

// 获取可参与的拼团
export function getAvailableGroups(productId, communityId, limit = 5) {
  return request({
    url: '/group/available',
    method: 'get',
    params: { productId, communityId, limit }
  })
}

// 创建拼团
export function createGroup(data) {
  return request({
    url: '/group/create',
    method: 'post',
    data
  })
}

// 参与拼团
export function joinGroup(data) {
  return request({
    url: '/group/join',
    method: 'post',
    data
  })
}

// 获取拼团详情
export function getGroupDetail(groupId) {
  return request({
    url: `/group/${groupId}`,
    method: 'get'
  })
}

// 获取用户拼团列表
export function getUserGroups(userId, status) {
  return request({
    url: `/group/user/${userId}`,
    method: 'get',
    params: { status }
  })
}

// 自动匹配拼团
export function autoMatchGroup(params) {
  return request({
    url: '/group/auto-match',
    method: 'post',
    params
  })
}

// 取消拼团
export function cancelGroup(groupId, userId) {
  return request({
    url: `/group/${groupId}/cancel`,
    method: 'post',
    params: { userId }
  })
}

// 获取拼团统计
export function getGroupStatistics(communityId) {
  return request({
    url: '/group/statistics',
    method: 'get',
    params: { communityId }
  })
}
