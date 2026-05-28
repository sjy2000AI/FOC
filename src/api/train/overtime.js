import request from '@/utils/request'

// 查询员工加班信息列表
export function listOvertime(query) {
  return request({
    url: '/train/overtime/list',
    method: 'get',
    params: query
  })
}

// 获取员工加班信息全量数据
export function listAllOvertime() {
  return request({
    url: '/train/overtime/listAll',
    method: 'get'
  })
}

// 查询员工加班信息详细
export function getOvertime(id) {
  return request({
    url: `/train/overtime/${id}`,
    method: 'get'
  })
}

export function getOver(startdate, createdate) {
  return request({
    url: `/train/overtime/getOver?startdate=${startdate}&createdate=${createdate}`,
    method: 'get'
  })
}

// 新增员工加班信息
export function addOvertime(data) {
  return request({
    url: '/train/overtime',
    method: 'post',
    data
  })
}

// 修改员工加班信息
export function updateOvertime(data) {
  return request({
    url: '/train/overtime',
    method: 'put',
    data
  })
}

// 删除员工加班信息
export function delOvertime(ids) {
  return request({
    url: `/train/overtime/${ids}`,
    method: 'delete'
  })
}
