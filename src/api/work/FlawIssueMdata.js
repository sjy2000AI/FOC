import request from '@/utils/request'

// 查询瑕疵问题类别主数据列表
export function listFlawIssueMdata(query) {
  return request({
    url: '/work/FlawIssueMdata/list',
    method: 'get',
    params: query
  })
}

// 查询瑕疵问题类别主数据详细
export function getFlawIssueMdata(id) {
  return request({
    url: '/work/FlawIssueMdata/' + id,
    method: 'get'
  })
}

// 新增瑕疵问题类别主数据
export function addFlawIssueMdata(data) {
  return request({
    url: '/work/FlawIssueMdata',
    method: 'post',
    data: data
  })
}

// 修改瑕疵问题类别主数据
export function updateFlawIssueMdata(data) {
  return request({
    url: '/work/FlawIssueMdata',
    method: 'put',
    data: data
  })
}

// 删除瑕疵问题类别主数据
export function delFlawIssueMdata(id) {
  return request({
    url: '/work/FlawIssueMdata/' + id,
    method: 'delete'
  })
}

// 获取瑕疵问题类别主数据全量数据，可直接用于三级连用下拉框的页面样式（后修改现在需通过processTypeCode）
export function listAllFlawIssueMdata(processTypeCode) {
  return request({
    url: '/work/FlawIssueMdata/listAll',
    method: 'get',
    params: { processTypeCode }
  })
}