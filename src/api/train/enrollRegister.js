import request from '@/utils/request'

/** 报名记录列表（管理端） */
export function listEnrollRegister(query) {
  return request({
    url: '/train/enroll/register/list',
    method: 'get',
    params: query
  })
}

/** 提交岗位资质报名 */
export function addEnrollRegister(data) {
  return request({
    url: '/train/enroll/register',
    method: 'post',
    data
  })
}
