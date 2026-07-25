import request from '@/utils/request'

// 查询订单列表
export function listOrder(query) {
  return request({
    url: '/admin/order/list',
    method: 'get',
    params: query
  })
}

// 查询可以结算订单列表
export function listOrderOver(query) {
  return request({
    url: '/admin/order/listOver',
    method: 'get',
    params: query
  })
}

// 查询订单详细
export function getOrder(id) {
  return request({
    url: '/admin/order/' + id,
    method: 'get'
  })
}

export function orderPrint(id) {
  return request({
    url: '/admin/order/print/' + id,
    method: 'get'
  })
}

// 新增订单
export function addOrder(data) {
  return request({
    url: '/admin/order',
    method: 'post',
    data: data
  })
}

// 修改订单
export function updateOrder(data) {
  return request({
    url: '/admin/order',
    method: 'put',
    data: data
  })
}

// 删除订单
export function delOrder(id) {
  return request({
    url: '/admin/order/' + id,
    method: 'delete'
  })
}

//
// 查询订单详细
export function getOrderAndStore(id) {
  return request({
    url: '/admin/order/storeAndGoods/' + id,
    method: 'get'
  })
}

// 查询订单详细
export function refundOrder(data) {
  return request({
    url: '/admin/order/refund',
    method: 'get',
    params: data
  })
}
