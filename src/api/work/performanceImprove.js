import request from '@/utils/request'

// 查询绩效改进列表
export function listPerformanceImprove(query) {
  return request({
    url: '/work/performanceImprove/list',
    method: 'get',
    params: query
  })
}

// 获取绩效改进全量数据
export function listAllPerformanceImprove() {
  return request({
    url: '/work/performanceImprove/listAll',
    method: 'get'
  })
}

// 查询绩效改进详细
export function getPerformanceImprove(id) {
  return request({
    url: `/work/performanceImprove/${id}`,
    method: 'get'
  })
}

// 新增绩效改进
export function addPerformanceImprove(data) {
  return request({
    url: '/work/performanceImprove',
    method: 'post',
    data
  })
}

// 修改绩效改进
export function updatePerformanceImprove(data) {
  return request({
    url: '/work/performanceImprove',
    method: 'put',
    data
  })
}

// 删除绩效改进
export function delPerformanceImprove(id) {
  return request({
    url: `/work/performanceImprove/${id}`,
    method: 'delete'
  })
}

// 数据导入提交绩效改进
export function submitPerformanceImport(data) {
  return request({
    url: '/work/performanceImprove/submit',
    method: 'post',
    data
  })
}

// 综合岗提交绩效改进
export function submitPerImpByGen(data) {
  return request({
    url: '/work/performanceImprove/genSubmit',
    method: 'post',
    data
  })
}

/**
 * 同意流程  OA审批通过（主任经理通用）
 * @param {*} params
 * @returns
 */
export function agreeProcess(data) {
  return request({
    url: `/flowable/task/complete`,
    method: 'post',
    data
  })
}

// 查询主任经理待办列表
export function deptlistPerformanceImprove(query) {
  return request({
    url: '/work/performanceImprove/deptlist',
    method: 'get',
    params: query
  })
}

// 刷新达成情况
export function refreshAchievements(data) {
  return request({
    url: '/work/performanceImprove/refreshAchievement',
    method: 'post',
    data
  })
}

/**
 * 查询流程详情
 * @param {string} businessId
 * @returns
 */
export function processDetail(businessId) {
  return request({
    url: `/flowable/instance/${businessId}`,
    method: 'get'
  })
}

/**
 * 更新OA公共表
 * @param {Object} data - 绩效改进数据
 * @returns
 */
export function updateOaPublicTable(data) {
  return request({
    url: '/work/performanceImprove/updateOaPublic',
    method: 'post',
    data
  })
}

/**
 * 驳回流程
 * @param {*} params
 * @returns
 */
export function rejectProcess(data) {
  return request({
    url: `/flowable/task/reject`,
    method: 'post',
    data
  })
}
