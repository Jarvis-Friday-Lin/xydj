import request from '@/utils/request'

// 查询回收分类列表
export function listRecycleSort(query) {
  return request({
    url: '/admin/recycleSort/list',
    method: 'get',
    params: query
  })
}

// 查询回收分类详细
export function getRecycleSort(id) {
  return request({
    url: '/admin/recycleSort/' + id,
    method: 'get'
  })
}

// 新增回收分类
export function addRecycleSort(data) {
  return request({
    url: '/admin/recycleSort',
    method: 'post',
    data: data
  })
}

// 修改回收分类
export function updateRecycleSort(data) {
  return request({
    url: '/admin/recycleSort',
    method: 'put',
    data: data
  })
}

// 删除回收分类
export function delRecycleSort(id) {
  return request({
    url: '/admin/recycleSort/' + id,
    method: 'delete'
  })
}
