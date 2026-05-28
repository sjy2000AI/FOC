import request from '@/utils/request'

// 查询SU客服排班列表
export function listMdataPost(query) {
  return request({
    url: '/fop-system/mdataPost/list',
    method: 'get',
    params: query
  })
}

// 获取SU客服排班全量数据
export function listAllMdataPost() {
  return request({
    url: '/fop-system/mdataPost/listAll',
    method: 'get'
  })
}

// 查询SU客服排班详细
export function getMdataPost(id) {
  return request({
    url: '/fop-system/mdataPost/' + id,
    method: 'get'
  })
}

// 新增SU客服排班
export function addMdataPost(data) {
  return request({
    url: '/fop-system/mdataPost',
    method: 'post',
    data: data
  })
}

// 修改SU客服排班
export function updateMdataPost(data) {
  return request({
    url: '/fop-system/mdataPost',
    method: 'put',
    data: data
  })
}

// 删除SU客服排班
export function delMdataPost(id) {
  return request({
    url: '/fop-system/mdataPost/' + id,
    method: 'delete'
  })
}
