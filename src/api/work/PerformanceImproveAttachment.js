import request from '@/utils/request'

// 查询绩效改进附件列表
export function listAttachment(query) {
  return request({
    url: '/work/attachment/list',
    method: 'get',
    params: query
  })
}

// 获取绩效改进附件全量数据
export function listAllAttachment() {
  return request({
    url: '/work/attachment/listAll',
    method: 'get'
  })
}

// 查询绩效改进附件详细
export function getAttachment(id) {
  return request({
    url: '/work/attachment/' + id,
    method: 'get'
  })
}

// 新增绩效改进附件
export function addAttachment(data) {
  return request({
    url: '/work/attachment',
    method: 'post',
    data: data
  })
}

// 修改绩效改进附件
export function updateAttachment(data) {
  return request({
    url: '/work/attachment',
    method: 'put',
    data: data
  })
}

// 删除绩效改进附件
export function delAttachment(id) {
  return request({
    url: '/work/attachment/' + id,
    method: 'delete'
  })
}
