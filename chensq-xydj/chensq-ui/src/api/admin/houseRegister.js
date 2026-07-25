import request from '@/utils/request'

// 查询房屋登记列表
export function listHouseRegister(query) {
  return request({
    url: '/admin/houseRegister/list',
    method: 'get',
    params: query
  })
}

// 查询房屋登记详细
export function getHouseRegister(id) {
  return request({
    url: '/admin/houseRegister/' + id,
    method: 'get'
  })
}

// 新增房屋登记
export function addHouseRegister(data) {
  return request({
    url: '/admin/houseRegister',
    method: 'post',
    data: data
  })
}

// 修改房屋登记
export function updateHouseRegister(data) {
  return request({
    url: '/admin/houseRegister',
    method: 'put',
    data: data
  })
}

// 删除房屋登记
export function delHouseRegister(id) {
  return request({
    url: '/admin/houseRegister/' + id,
    method: 'delete'
  })

}
// 批量通过房屋申请
export function passHouseRegistration(data) {
  return request({
    url: '/admin/houseRegistration/pass',
    data:data,
    method:'put'
  })
}

//批量拒绝房屋申请
export function refuseHouseRegistration(data) {
  return request({
    url: '/admin/houseRegistration/refuse',
    data:data,
    method:'put'
  })}
