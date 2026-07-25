import request from '@/utils/request'

// 查询商户列表
export function listStore(query) {
  return request({
    url: '/admin/store/list',
    method: 'get',
    params: query
  })
}

export function list2Store(query) {
  return request({
    url: '/admin/store/list2',
    method: 'get',
    params: query
  })
}

// 查询商户详细
export function getStore(id) {
  return request({
    url: '/admin/store/' + id,
    method: 'get'
  })
}
// 新增商户
export function addStore(data) {
  return request({
    url: '/admin/store',
    method: 'post',
    data: data
  })
}

// 修改商户
export function updateStore(data) {
  return request({
    url: '/admin/store',
    method: 'put',
    data: data
  })
}
export function updatePrintData(data) {
  return request({
    url: '/admin/store/printData',
    method: 'put',
    data: data
  })
}

export function testPrint(data) {
  return request({
    url: '/admin/store/print/status',
    method: 'post',
    data: data
  })
}

// 删除商户
export function delStore(id) {
  return request({
    url: '/admin/store/' + id,
    method: 'delete'
  })
}

export function getDivideByStoreId(id){
  return request({
    url: '/admin/storeOperate/store/'+id,
    method: 'get'
  })
}
