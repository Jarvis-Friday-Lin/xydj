import request from '@/utils/request'

// 查询物业缴费列表
export function getByUserId(userId) {
  return request({
    url: `/admin/payment/select/${userId}`,
    method: 'get'
  })
}

// 查询物业缴费详细
export function addRecord(data) {
  return request({
    url: '/admin/payment/record',
    method: 'post',
    data: data
  })
}

export function delRecord(data) {
  return request({
    url: `/admin/payment/record/del/${data.id}`,
    method: 'get',
    params: {userId: data.userId}
  })
}


