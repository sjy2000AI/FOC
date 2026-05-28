import request from '@/utils/request'

// 查询员工非作业信息接口列表
export function listNontime(query) {
  return request({
    url: '/train/nontime/list',
    method: 'get',
    params: query
  })
}

// 获取员工非作业信息接口全量数据
export function listAllNontime() {
  return request({
    url: '/train/nontime/listAll',
    method: 'get'
  })
}

// 查询员工非作业信息接口详细
export function getNontime(ids) {
  return request({
    url: `/train/nontime/${ids}`,
    method: 'get'
  })
}

export function getNon(startdate, createdate) {
  return request({
    url: `/train/nontime/getNon?startdate=${startdate}&createdate=${createdate}`,
    method: 'get'
  })
}

// 新增员工非作业信息接口
export function addNontime(data) {
  return request({
    url: '/train/nontime',
    method: 'post',
    data
  })
}

// 修改员工非作业信息接口
export function updateNontime(data) {
  return request({
    url: '/train/nontime',
    method: 'put',
    data
  })
}

// 删除员工非作业信息接口
export function delNontime(ids) {
  return request({
    url: `/train/nontime/${ids}`,
    method: 'delete'
  })
}
