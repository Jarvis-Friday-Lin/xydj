import request from '@/utils/request'

export function listWxUser(query) {
  return request({
    url: '/admin/wxUser/list',
    method: 'get',
    params: query
  })
}

export function updateWxUser(data) {
  return request({
    url: '/admin/wxUser',
    method: 'put',
    data: data
  })
}
