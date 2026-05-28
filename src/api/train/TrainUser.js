import request from '@/utils/request'

// 查询用户列表
export function listUser(query) {
  return request({
    url: '/fop-system/user/list',
    method: 'get',
    params: query
  })
}

// 查询人员管理列表
export function listTrainUser(query1) {
  return request({
    url: '/train/TrainUser/list',
    method: 'get',
    params: query1
  })
}

// 查询人员管理详细
export function getTrainUser(id) {
  return request({
    url: `/train/TrainUser/${id}`,
    method: 'get'
  })
}

// 新增人员管理
export function addTrainUser(data) {
  return request({
    url: '/train/TrainUser',
    method: 'post',
    data
  })
}

// 修改人员管理
export function updateTrainUser(data) {
  return request({
    url: '/train/TrainUser',
    method: 'put',
    data
  })
}

// 删除人员管理
export function delTrainUser(id) {
  return request({
    url: `/train/TrainUser/${id}`,
    method: 'delete'
  })
}

// 查询培训标签列表
export function listLabel(query) {
  return request({
    url: '/train/label/list',
    method: 'get',
    params: query
  })
}

// 查询培训标签详细
export function getLabel(id) {
  return request({
    url: `/train/label/${id}`,
    method: 'get'
  })
}

// 新增培训标签
export function addLabel(data) {
  return request({
    url: '/train/label',
    method: 'post',
    data
  })
}

// 删除培训标签
export function delLabel(id) {
  return request({
    url: `/train/label/'${id}`,
    method: 'delete'
  })
}

export function insertUsers(data) {
  return request({
    url: '/train/TrainUser/addUsers',
    method: 'post',
    data
  })
}

export function addsLabel(data) {
  return request({
    url: '/train/label/adds',
    method: 'post',
    data
  })
}
