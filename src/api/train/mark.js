import request from '@/utils/request'

// 查询员工积分档案列表
export function listMark(query) {
  return request({
    url: '/train/mark/list',
    method: 'get',
    params: query
  })
}

// 获取员工积分档案全量数据
export function listAllMark() {
  return request({
    url: '/train/mark/listAll',
    method: 'get'
  })
}

// 查询员工积分档案详细
export function getMark(id) {
  return request({
    url: `/train/mark/${id}`,
    method: 'get'
  })
}

// 新增员工积分档案
export function addMark(data) {
  return request({
    url: '/train/mark',
    method: 'post',
    data
  })
}

// 修改员工积分档案
export function updateMark(data) {
  return request({
    url: '/train/mark',
    method: 'put',
    data
  })
}

// 删除员工积分档案
export function delMark(id) {
  return request({
    url: `/train/mark/${id}`,
    method: 'delete'
  })
}
