import request from '@/utils/request'

// 查询问题分析列表
export function listJiralist(query) {
  return request({
    url: '/fop-system/jiralist/list',
    method: 'get',
    params: query
  })
}

// 获取问题分析全量数据
export function listAllJiralist() {
  return request({
    url: '/fop-system/jiralist/listAll',
    method: 'get'
  })
}

// 查询问题分析详细
export function getJiralist(id) {
  return request({
    url: '/fop-system/jiralist/' + id,
    method: 'get'
  })
}

// 新增问题分析
export function addJiralist(data) {
  return request({
    url: '/fop-system/jiralist',
    method: 'post',
    data: data
  })
}

// 修改问题分析
export function updateJiralist(data) {
  return request({
    url: '/fop-system/jiralist',
    method: 'put',
    data: data
  })
}

// 删除问题分析
export function delJiralist(id) {
  return request({
    url: '/fop-system/jiralist/' + id,
    method: 'delete'
  })
}

// 归档方法
export function pigeonholelist(id) {
  return request({
    url: '/fop-system/jiralist/' + id,
    method: 'put'
  })
}


// 同步Jira问题
export function syncJiraIssues(jql) {
  return request({
    url: '/fop-system/jiralist/pullData',
    method: 'post',
    params: { jql: jql }
  });
}