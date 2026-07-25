import request from '@/utils/request'

// 查询小区列表
export function listCommunity(query) {
  return request({
    url: '/admin/community/list',
    method: 'get',
    params: query
  })
}

export function listByDeptId(query) {
  return request({
    url: '/admin/community/listByDeptId',
    method: 'get',
    params: query
  })
}

// 查询小区详细
export function getCommunity(communityId) {
  return request({
    url: '/admin/community/' + communityId,
    method: 'get'
  })
}

// 新增小区
export function addCommunity(data) {
  return request({
    url: '/admin/community',
    method: 'post',
    data: data
  })
}

// 修改小区
export function updateCommunity(data) {
  return request({
    url: '/admin/community',
    method: 'put',
    data: data
  })
}


export function updateOpt(flag, data) {
  switch (flag){
    case 0:
      return request({
        url: '/admin/community/lou',
        method: 'put',
        data: data
      })
    case 1:
      return request({
        url: '/admin/community/pay',
        method: 'put',
        data: data
      })
    case 2:
      return request({
        url: '/admin/community/link',
        method: 'put',
        data: data
      })
  }

}

// 删除小区
export function delCommunity(communityId) {
  return request({
    url: '/admin/community/' + communityId,
    method: 'delete'
  })
}

