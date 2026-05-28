import request from '@/utils/request'

// 查询质量抽检主数据维护列表
export function listQualitySamplingMdata(query) {
  return request({
    url: '/work/qualitySamplingMdata/list',
    method: 'get',
    params: query
  })
}

// 获取质量抽检主数据维护全量数据
export function listAllQualitySamplingMdata() {
  return request({
    url: '/work/qualitySamplingMdata/listAll',
    method: 'get'
  })
}

// 查询质量抽检主数据维护详细
export function getQualitySamplingMdata(id) {
  return request({
    url: '/work/qualitySamplingMdata/' + id,
    method: 'get'
  })
}

// 新增质量抽检主数据维护
export function addQualitySamplingMdata(data) {
  return request({
    url: '/work/qualitySamplingMdata',
    method: 'post',
    data: data
  })
}

// 修改质量抽检主数据维护
export function updateQualitySamplingMdata(data) {
  return request({
    url: '/work/qualitySamplingMdata',
    method: 'put',
    data: data
  })
}

// 删除质量抽检主数据维护
export function delQualitySamplingMdata(id) {
  return request({
    url: '/work/qualitySamplingMdata/' + id,
    method: 'delete'
  })
}

// 查询质量抽检项目分类主数据
export function listQualitySamplingMdataCategory() {
  return request({
    url: '/work/qualitySamplingMdata/Category',
    method: 'get'
  })
}
