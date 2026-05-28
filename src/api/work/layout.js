import request from '@/utils/request'

// 查询自定义布局列表
export function listLayout(query) {
  return request({
    url: '/fop-system/layout-custom/list',
    method: 'get',
    params: query
  })
}

// 获取自定义布局全量数据
export function listAllLayout() {
  return request({
    url: '/fop-system/layout-custom/listAll',
    method: 'get'
  })
}

// 查询自定义布局详细
export function getLayout(id) {
  return request({
    url: `/fop-system/layout-custom/${id}`,
    method: 'get'
  })
}

// 新增自定义布局
export function addLayout(data) {
  return request({
    url: '/fop-system/layout-custom',
    method: 'post',
    data
  })
}

// 修改自定义布局
export function updateLayout(data) {
  return request({
    url: '/fop-system/layout-custom',
    method: 'put',
    data
  })
}

// 删除自定义布局
export function delLayout(id) {
  return request({
    url: `/fop-system/layout-custom/${id}`,
    method: 'delete'
  })
}
