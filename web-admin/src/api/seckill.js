import request from './request'

/**
 * 秒杀管理API
 * 提供秒杀相关的接口调用
 */

/**
 * 分页查询秒杀商品列表
 * @param {Object} params 查询参数
 */
export function getSeckillPage(params) {
  return request({
    url: '/api/seckill/page',
    method: 'get',
    params
  })
}

/**
 * 获取秒杀商品详情
 * @param {Number} id 秒杀商品ID
 */
export function getSeckillById(id) {
  return request({
    url: `/api/seckill/${id}`,
    method: 'get'
  })
}

/**
 * 获取进行中的秒杀
 */
export function getOngoingSeckill() {
  return request({
    url: '/api/seckill/ongoing',
    method: 'get'
  })
}

/**
 * 创建秒杀活动
 * @param {Object} data 秒杀数据
 */
export function createSeckill(data) {
  return request({
    url: '/api/seckill',
    method: 'post',
    data
  })
}

/**
 * 更新秒杀活动
 * @param {Object} data 秒杀数据
 */
export function updateSeckill(data) {
  return request({
    url: '/api/seckill',
    method: 'put',
    data
  })
}

/**
 * 取消秒杀活动
 * @param {Number} id 秒杀商品ID
 */
export function cancelSeckill(id) {
  return request({
    url: `/api/seckill/${id}/cancel`,
    method: 'put'
  })
}

/**
 * 预热秒杀库存
 * @param {Number} id 秒杀商品ID
 */
export function warmUpSeckillStock(id) {
  return request({
    url: `/api/seckill/${id}/warm-up`,
    method: 'post'
  })
}
