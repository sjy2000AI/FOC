import request from '@/utils/request'

// 查询带教管理列表
export function listTrainTutor(query) {
  return request({
    url: '/train/TrainTutor/list',
    method: 'get',
    params: query
  })
}

// 查询带教管理详细
export function getTrainTutor(id) {
  return request({
    url: `/train/TrainTutor/${id}`,
    method: 'get'
  })
}

// 新增带教管理
export function addTrainTutor(data) {
  return request({
    url: '/train/TrainTutor',
    method: 'post',
    data
  })
}

// 修改带教管理
export function updateTrainTutor(data) {
  return request({
    url: '/train/TrainTutor',
    method: 'put',
    data
  })
}

// 删除带教管理
export function delTrainTutor(id) {
  return request({
    url: `/train/TrainTutor/${id}`,
    method: 'delete'
  })
}
