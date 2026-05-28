import request from '@/utils/request'

// 查询我的培训通知列表
export function listIssueSub(query) {
  return request({
    url: '/train/IssueSub/list',
    method: 'get',
    params: query
  })
}

// 获取我的培训通知全量数据
export function listAllIssueSub() {
  return request({
    url: '/train/IssueSub/listAll',
    method: 'get'
  })
}

// 查询我的培训通知详细
export function getIssueSub(id) {
  return request({
    url: '/train/IssueSub/' + id,
    method: 'get'
  })
}

// 新增我的培训通知
export function addIssueSub(data) {
  return request({
    url: '/train/IssueSub',
    method: 'post',
    data: data
  })
}

// 修改我的培训通知
export function updateIssueSub(data) {
  return request({
    url: '/train/IssueSub',
    method: 'put',
    data: data
  })
}

// 删除我的培训通知
export function delIssueSub(id) {
  return request({
    url: '/train/IssueSub/' + id,
    method: 'delete'
  })
}

export function sendDate(data) {
    return request({
        url: '/train/IssueSub/sendDate',
        method: 'post',
        data
    })
}
