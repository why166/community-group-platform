import request from './request'

/**
 * 商品管理API
 * 提供商品相关的接口调用
 */

/**
 * 分页查询商品列表
 * @param {Object} params 查询参数
 */
export function getProductPage(params) {
  return request({
    url: '/api/product/page',
    method: 'post',
    data: params
  })
}

/**
 * 获取商品详情
 * @param {Number} id 商品ID
 */
export function getProductById(id) {
  return request({
    url: `/api/product/${id}`,
    method: 'get'
  })
}

/**
 * 获取热门商品
 * @param {Number} limit 数量限制
 */
export function getHotProducts(limit = 10) {
  return request({
    url: '/api/product/hot',
    method: 'get',
    params: { limit }
  })
}

/**
 * 创建商品
 * @param {Object} data 商品数据
 */
export function createProduct(data) {
  return request({
    url: '/api/product',
    method: 'post',
    data
  })
}

/**
 * 更新商品
 * @param {Object} data 商品数据
 */
export function updateProduct(data) {
  return request({
    url: '/api/product',
    method: 'put',
    data
  })
}

/**
 * 商品上架
 * @param {Number} id 商品ID
 */
export function onShelfProduct(id) {
  return request({
    url: `/api/product/${id}/on-shelf`,
    method: 'put'
  })
}

/**
 * 商品下架
 * @param {Number} id 商品ID
 */
export function offShelfProduct(id) {
  return request({
    url: `/api/product/${id}/off-shelf`,
    method: 'put'
  })
}

/**
 * 删除商品
 * @param {Number} id 商品ID
 */
export function deleteProduct(id) {
  return request({
    url: `/api/product/${id}`,
    method: 'delete'
  })
}

/**
 * 预热商品库存
 * @param {Number} id 商品ID
 */
export function warmUpStock(id) {
  return request({
    url: `/api/product/${id}/warm-up`,
    method: 'post'
  })
}
