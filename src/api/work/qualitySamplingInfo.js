import request from '@/utils/request'

// 查询质量抽检子表列表
export function listQualitySamplingInfo(query) {
  return request({
    url: '/work/qualitySamplingInfo/list',
    method: 'get',
    params: query
  })
}

// 获取质量抽检子表全量数据
export function listAllQualitySamplingInfo() {
  return request({
    url: '/work/qualitySamplingInfo/listAll',
    method: 'get'
  })
}

// 查询质量抽检子表详细
export function getQualitySamplingInfo(id) {
  return request({
    url: `/work/qualitySamplingInfo/${id}`,
    method: 'get'
  })
}

// 新增质量抽检子表
export function addQualitySamplingInfo(data) {
  return request({
    url: '/work/qualitySamplingInfo',
    method: 'post',
    data
  })
}

// 修改质量抽检子表
export function updateQualitySamplingInfo(data) {
  return request({
    url: '/work/qualitySamplingInfo',
    method: 'put',
    data
  })
}

// 删除质量抽检子表
export function delQualitySamplingInfo(id) {
  return request({
    url: `/work/qualitySamplingInfo/${id}`,
    method: 'delete'
  })
}

// 查询我的质量抽检待办列表
export function listQualitySamplingPendingInfo(query) {
  return request({
    url: '/work/qualitySamplingInfo/qualitySamplingPending',
    method: 'get',
    params: query
  })
}

// 暂存质量抽检数据
export function saveQuaSamFlawDraft(data) {
  return request({
    url: '/work/qualitySamplingInfo/draft',
    method: 'post',
    data
  });
}

// 质量抽检审批提交
export function submitQuaSamFlaw(data) {
  return request({
    url: '/work/qualitySamplingInfo/appealSubmit',
    method: 'post',
    data
  });
}

// 获取批次列表
export function getflawPushTimes(documentNumber) {
  return request({
    url: '/work/qualitySamplingInfo/flawPushTimes',
    method: 'get',
    params: { documentNumber }
  });
}

// 获取费用小类和校验点下拉数据
export function getDropdownData(documentNumber) {
  return request({
    url: '/work/qualitySamplingInfo/dropdownData',
    method: 'get',
    params: { documentNumber }
  });
}


// 查询我的抽检列表
export function listMyQuaSamInfo(query) {
  return request({
    url: '/work/qualitySamplingInfo/MyQuaSamInfo',
    method: 'get',
    params: query
  })
}