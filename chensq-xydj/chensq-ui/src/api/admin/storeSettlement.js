import request from '@/utils/request'

// 查询商家结算记录列表
export function listStoreSettlement(query) {
  return request({
    url: '/admin/storeSettlement/list',
    method: 'get',
    params: query
  })
}

// 查询商家结算记录详细
export function getStoreSettlement(id) {
  return request({
    url: '/admin/storeSettlement/' + id,
    method: 'get'
  })
}

// 新增商家结算记录
export function addStoreSettlement(data) {
  return request({
    url: '/admin/storeSettlement',
    method: 'post',
    data: data
  })
}

// 修改商家结算记录
export function updateStoreSettlement(data) {
  return request({
    url: '/admin/storeSettlement',
    method: 'put',
    data: data
  })
}

// 删除商家结算记录
export function delStoreSettlement(id) {
  return request({
    url: '/admin/storeSettlement/' + id,
    method: 'delete'
  })
}

// 删除商家结算记录
export function closeSettlement(data) {
  return request({
    url: '/admin/storeSettlement/close',
    method: 'post',
    data: data
  })
}
