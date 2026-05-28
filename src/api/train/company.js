import request from '@/utils/request'

// 查询公司结果汇总列表
export function listCompany(query) {
  return request({
    url: '/train/company/list',
    method: 'get',
    params: query
  })
}

// 获取公司结果汇总全量数据
export function listAllCompany() {
  return request({
    url: '/train/company/listAll',
    method: 'get'
  })
}

// 查询公司结果汇总详细
export function getCompany(id) {
  return request({
    url: `/train/company/${id}`,
    method: 'get'
  })
}

// 新增公司结果汇总
export function addCompany(data) {
  return request({
    url: '/train/company',
    method: 'post',
    data
  })
}

// 修改公司结果汇总
export function updateCompany(data) {
  return request({
    url: '/train/company',
    method: 'put',
    data
  })
}

// 删除公司结果汇总
export function delCompany(id) {
  return request({
    url: `/train/company/${id}`,
    method: 'delete'
  })
}
