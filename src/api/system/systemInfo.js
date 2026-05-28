import request from '@/utils/request'

// 获取所有外链系统信息
export function listSystemInfo(query) {
  return request({
    url: '/fop-system/systeminfo/list',
    method: 'get',
    data: query
  })
}

// 提交外链系统的修改
export function commitOut(data) {
  return request({
    url: '/fop-system/systeminfo/outSystem',
    method: 'post',
    data
  })
}

// 获取所有外链系统信息
export function getOut() {
  return request({
    url: '/fop-system/systeminfo/outSystem',
    method: 'get'
  })
}
