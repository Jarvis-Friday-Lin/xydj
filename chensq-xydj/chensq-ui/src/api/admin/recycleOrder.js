import request from '@/utils/request'

// 查询回收下单列表
export function listRecycleOrder(query) {
  return request({
    url: '/admin/recycleOrder/list',
    method: 'get',
    params: query
  })
}

// 查询回收下单详细
export function getRecycleOrder(id) {
  return request({
    url: '/admin/recycleOrder/' + id,
    method: 'get'
  })
}

// 新增回收下单
export function addRecycleOrder(data) {
  return request({
    url: '/admin/recycleOrder',
    method: 'post',
    data: data
  })
}

// 修改回收下单
export function updateRecycleOrder(data) {
  return request({
    url: '/admin/recycleOrder',
    method: 'put',
    data: data
  })
}

// 删除回收下单
export function delRecycleOrder(id) {
  return request({
    url: '/admin/recycleOrder/' + id,
    method: 'delete'
  })
}
