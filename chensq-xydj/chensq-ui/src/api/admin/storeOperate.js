import request from '@/utils/request'

// 查询商户运营列表
export function listStoreOperate(query) {
  return request({
    url: '/admin/storeOperate/list',
    method: 'get',
    params: query
  })
}

// 查询商户运营详细
export function getStoreOperate(id) {
  return request({
    url: '/admin/storeOperate/' + id,
    method: 'get'
  })
}

// 新增商户运营
export function addStoreOperate(data) {
  return request({
    url: '/admin/storeOperate',
    method: 'post',
    data: data
  })
}

// 修改商户运营
export function updateStoreOperate(data) {
  return request({
    url: '/admin/storeOperate',
    method: 'put',
    data: data
  })
}

// 删除商户运营
export function delStoreOperate(id) {
  return request({
    url: '/admin/storeOperate/' + id,
    method: 'delete'
  })
}
