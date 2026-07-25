import request from '@/utils/request'

// 查询小区列表
export function listUser(query) {
  return request({
    url: '/admin/community/user/list',
    method: 'get',
    params: query
  })
}

// 查询小区详细
export function getUser(id) {
  return request({
    url: '/admin/community/user/' + id,
    method: 'get'
  })
}

// 新增小区
export function addUser(data) {
  return request({
    url: '/admin/community/user',
    method: 'post',
    data: data
  })
}

// 修改小区
export function updateUser(data) {
  return request({
    url: '/admin/community/user',
    method: 'put',
    data: data
  })
}

// 删除小区
export function delUser(id) {
  return request({
    url: '/admin/community/user/' + id,
    method: 'delete'
  })
}
