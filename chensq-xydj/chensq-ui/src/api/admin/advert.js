import request from '@/utils/request'

// 查询广告列表
export function listAdvert(query) {
  return request({
    url: '/admin/advert/list',
    method: 'get',
    params: query
  })
}

// 查询广告详细
export function getAdvert(id) {
  return request({
    url: '/admin/advert/' + id,
    method: 'get'
  })
}

// 新增广告
export function addAdvert(data) {
  return request({
    url: '/admin/advert',
    method: 'post',
    data: data
  })
}

// 修改广告
export function updateAdvert(data) {
  return request({
    url: '/admin/advert',
    method: 'put',
    data: data
  })
}

// 删除广告
export function delAdvert(id) {
  return request({
    url: '/admin/advert/' + id,
    method: 'delete'
  })
}
