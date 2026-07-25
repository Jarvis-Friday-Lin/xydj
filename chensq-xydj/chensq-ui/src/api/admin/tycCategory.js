import request from '@/utils/request'

// 查询分类列表
export function listTycCategory(query) {
  return request({
    url: '/admin/tycCategory/list',
    method: 'get',
    params: query
  })
}

// 查询分类详细
export function getTycCategory(id) {
  return request({
    url: '/admin/tycCategory/' + id,
    method: 'get'
  })
}

// 新增分类
export function addTycCategory(data) {
  return request({
    url: '/admin/tycCategory',
    method: 'post',
    data: data
  })
}

// 修改分类
export function updateTycCategory(data) {
  return request({
    url: '/admin/tycCategory',
    method: 'put',
    data: data
  })
}

// 删除分类
export function delTycCategory(id) {
  return request({
    url: '/admin/tycCategory/' + id,
    method: 'delete'
  })
}
