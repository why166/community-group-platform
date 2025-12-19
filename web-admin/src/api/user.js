import request from './request'

/**
 * 用户管理API
 * 提供用户相关的接口调用
 */

/**
 * 用户注册
 * @param {Object} data 注册数据
 */
export function register(data) {
  return request({
    url: '/api/user/register',
    method: 'post',
    data
  })
}

/**
 * 用户登录
 * @param {Object} data 登录数据
 */
export function login(data) {
  return request({
    url: '/api/user/login',
    method: 'post',
    data
  })
}

/**
 * 刷新令牌
 * @param {String} refreshToken 刷新令牌
 */
export function refreshToken(refreshToken) {
  return request({
    url: '/api/user/refresh-token',
    method: 'post',
    params: { refreshToken }
  })
}

/**
 * 获取用户信息
 * @param {Number} userId 用户ID
 */
export function getUserInfo(userId) {
  return request({
    url: `/api/user/${userId}`,
    method: 'get'
  })
}

/**
 * 更新用户信息
 * @param {Number} userId 用户ID
 * @param {Object} data 用户数据
 */
export function updateUserInfo(userId, data) {
  return request({
    url: `/api/user/${userId}`,
    method: 'put',
    params: data
  })
}

/**
 * 修改密码
 * @param {Number} userId 用户ID
 * @param {String} oldPassword 旧密码
 * @param {String} newPassword 新密码
 */
export function changePassword(userId, oldPassword, newPassword) {
  return request({
    url: `/api/user/${userId}/password`,
    method: 'put',
    params: { oldPassword, newPassword }
  })
}

/**
 * 退出登录
 * @param {Number} userId 用户ID
 */
export function logout(userId) {
  return request({
    url: `/api/user/${userId}/logout`,
    method: 'post'
  })
}
