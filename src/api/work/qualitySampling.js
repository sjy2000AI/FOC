import request from '@/utils/request'

// 查询质量抽检管理列表
export function listQualitySampling(query) {
  return request({
    url: '/work/qualitySampling/list',
    method: 'get',
    params: query
  })
}

// 获取质量抽检管理全量数据
export function listAllQualitySampling() {
  return request({
    url: '/work/qualitySampling/listAll',
    method: 'get'
  })
}

// 查询质量抽检管理详细
export function getQualitySampling(id) {
  return request({
    url: `/work/qualitySampling/${id}`,
    method: 'get'
  })
}

// 获取我的质量抽检草稿
export function getMyQuaSamDraft() {
  return request({
    url: '/work/qualitySampling/draft',
    method: 'get'
  })
}

// 新增质量抽检管理
export function addQualitySampling(data) {
  return request({
    url: '/work/qualitySampling',
    method: 'post',
    data
  })
}

// 修改质量抽检管理
export function updateQualitySampling(data) {
  return request({
    url: '/work/qualitySampling',
    method: 'put',
    data
  })
}

// 删除质量抽检管理
export function delQualitySampling(id) {
  return request({
    url: `/work/qualitySampling/${id}`,
    method: 'delete'
  })
}

// 保存质量抽检草稿
export function saveQualitySamplingDraft(data) {
  return request({
    url: '/work/qualitySampling/draft',
    method: 'post',
    data
  })
}

// 发布任务
export function publishQualitySamplingTask(data) {
  return request({
    url: '/work/qualitySampling/publish',
    method: 'post',
    data
  })
}

// 获取历史抽检数据
export function listHistorySampling(query) {
  return request({
    url: '/work/qualitySampling/historySampling',
    method: 'get',
    params: query
  })
}

// 终止任务
export function endQualitySamplingTask(data) {
  return request({
    url: '/work/qualitySampling/endTask',
    method: 'post',
    data
  })
}
