import request from '@/utils/request'

// 查询培训场次信息列表
export function listTime(query) {
  return request({
    url: '/train/time/list',
    method: 'get',
    params: query
  })
}

// 获取培训场次信息全量数据
export function listAllTime() {
  return request({
    url: '/train/time/listAll',
    method: 'get'
  })
}

// 查询培训场次信息详细
export function getTime(id) {
  return request({
    url: '/train/time/' + id,
    method: 'get'
  })
}

// 新增培训场次信息
export function addTime(data) {
  return request({
    url: '/train/time',
    method: 'post',
    data: data
  })
}

// 修改培训场次信息
export function updateTime(data) {
  return request({
    url: '/train/time',
    method: 'put',
    data: data
  })
}

// 删除培训场次信息
export function delTime(id) {
  return request({
    url: '/train/time/' + id,
    method: 'delete'
  })
}

// 培训场次时间状态更新
export function updateDataList() {
  return request({
    url: '/train/time/updateDataList',
    method: 'get'
  })
}

export function delFileLes(id) {
  return request({
    url: `/train/time/delFileLes/${id}`,
    method: 'get'
  })
}
export function delFilePhoto(id) {
  return request({
    url: `/train/time/delFilePhoto/${id}`,
    method: 'get'
  })
}
