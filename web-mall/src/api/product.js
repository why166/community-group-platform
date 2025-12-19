import request from './request'

// 获取商品列表
export function getProductList(params) {
  return request({
    url: '/product/page',
    method: 'post',
    data: params
  })
}

// 获取商品详情
export function getProductDetail(id) {
  return request({
    url: `/product/${id}`,
    method: 'get'
  })
}

// 获取热门商品
export function getHotProducts(limit = 8) {
  return request({
    url: '/product/hot',
    method: 'get',
    params: { limit }
  })
}

// 获取分类列表
export function getCategoryList() {
  return request({
    url: '/category/tree',
    method: 'get'
  })
}

// 获取秒杀商品列表
export function getSeckillList(params) {
  return request({
    url: '/seckill/page',
    method: 'get',
    params
  })
}

// 获取进行中的秒杀商品
export function getOngoingSeckill() {
  return request({
    url: '/seckill/ongoing',
    method: 'get'
  })
}

// 获取秒杀商品详情
export function getSeckillDetail(id) {
  return request({
    url: `/seckill/${id}`,
    method: 'get'
  })
}

// 执行秒杀
export function doSeckill(seckillId, userId, quantity = 1) {
  return request({
    url: `/seckill/${seckillId}/do`,
    method: 'post',
    params: { userId, quantity }
  })
}
