import request from '@/utils/request'

// 查询瑕疵代办列表
export function listFlawpending(query) {
  return request({
    url: '/work/flawpending/list',
    method: 'get',
    params: query
  })
}

// 查询瑕疵代办列表（超长url的情况）
export function listFlawpendingByProcessNumbers(query) {
  return request({
    url: '/work/flawpending/listByProcessNumbers',
    method: 'post',
    data: query
  })
}

// 查询瑕疵代办列表
export function listMyFlawpending(query) {
  return request({
    url: '/work/flawpending/mylist',
    method: 'get',
    params: query
  })
}

// 获取瑕疵代办全量数据
export function listAllFlawpending() {
  return request({
    url: '/work/flawpending/listAll',
    method: 'get'
  })
}

// 查询瑕疵代办详细
export function getFlawpending(id) {
  return request({
    url: `/work/flawpending/${id}`,
    method: 'get'
  })
}


// 根据流程编号查询瑕疵代办详细
export function getFlawpendingPro(processNumber) {
  return request({
    url: `/work/flawpendingCopy/pro/${processNumber}`,
    method: 'get'
  })
}

// 新增瑕疵代办
export function addFlawpending(data) {
  return request({
    url: '/work/flawpending',
    method: 'post',
    data
  })
}

// 修改瑕疵代办
export function updateFlawpending(data) {
  return request({
    url: '/work/flawpending',
    method: 'put',
    data
  })
}

// 删除瑕疵代办
export function delFlawpending(id) {
  return request({
    url: `/work/flawpending/${id}`,
    method: 'delete'
  })
}

// 获取部门改善子措施图表所需数据
export function getChartData(params) {
  return request({
    url: '/work/flawpending/chartData',
    method: 'get',
    params
  })
}

// 获取我的瑕疵页面图表所需数据
export function getMyChartData(params) {
  return request({
    url: '/work/flawpending/myChartData',
    method: 'get',
    params
  })
}

// 获取风险等级分布图表描述
export function getChartDescription() {
  return request({
    url: '/work/flawpending/chartDescription',
    method: 'get'
  })
}

// 修改/提交审核岗提交按钮方法
export function updateAuditFlawpending(data, currentDept) {
  return request({
    url: `/work/flawpending/updateAuditFlawpending/${currentDept}`,
    method: 'put',
    data
  })
}

// 暂存方法
export function updateAuditFlawpendingTemp(data) {
  return request({
    url: '/work/flawpending/updateAuditFlawpendingTemp',
    method: 'put',
    data
  })
}

// 主任经理提交方法
export function updateLeaderFlawpending(data, identity) {
  return request({
    url: `/work/flawpending/updateLeaderFlawpending/${identity}`,
    method: 'put',
    data
  })
}

// 主任经理暂存方法
export function updateLeaderFlawpendingTemp(data) {
  return request({
    url: '/work/flawpending/updateLeaderFlawpendingTemp',
    method: 'put',
    data
  })
}

/**
 * 批量更新质量周期注册信息
 * @param data 包含多个待更新记录的数组对象
 * @returns {Promise}
 */
export function batchUpdateQualityCycleRegistration(data) {
  return request({
    url: '/work/flawpending/batchUpdate',
    method: 'post',
    data
  })
}

export function listDeptFlawpending(query) {
  return request({
    url: '/work/flawpending/deptlist',
    method: 'get',
    params: query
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
 * 审批链预览
 * @param {string} flowInstanceId
 * @returns
 */
export function flowPreview(flowInstanceId) {
  return request({
    url: `/flowable/instance/${flowInstanceId}/preview`,
    method: 'post'
  })
}

/**
 * 同意流程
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

/**
 * 同意流程
 * @param {*} params
 * @returns
 */
export function agreeAutoProcess(data) {
  return request({
    url: `/flowable/task/autoComplete`,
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

// 查询瑕疵代办列表(质量循环登记页面使用)
export function listQuaFlawpending(query) {
  return request({
    url: '/work/flawpending/listQua',
    method: 'get',
    params: query
  })
}

// 获取本日新增质量事故单量
export function getQuaCount() {
  return request({
    url: '/work/flawpending/QuaCount',
    method: 'get',
  })
}

// 获取瑕疵单量
export function getDocumentXcCount() {
  return request({
    url: '/work/flawpending/XcCount',
    method: 'get',
  })
}

// 获取我的部门公告
export function getMyNotice(myDept) {
  return request({
    url: '/work/flawpending/getMyDeptNotice',
    method: 'get',
    params: {
      myDept: myDept
    }
  })
}

// 获取我的部门公告
export function getMyQuaCount() {
  return request({
    url: '/work/flawpending/getMyQuaCount',
    method: 'get'
  })
}


export function getTip(documentNumber, processNumber) {
  return request({
    url: `/work/flawpending/tip/${documentNumber}/${processNumber}`,
    method: 'get'
  })
}

export function getNum(num) {
  return request({
    url: `/work/flawpending/num/${num}`,
    method: 'get'
  })
}

export function getInfoNum(num) {
  return request({
    url: `/work/flawpending/info/${num}`,
    method: 'get'
  })
}

// 获取对应单子的申诉倒计天数
export function getAppealLeftDays(processNumber) {
  return request({
    url: '/work/flawpending/getAppealLeftDays',
    method: 'get',
    params: {
      processNumber
    }
  })
}

// 获取瑕疵责任节点对应下拉选项
export function getXcNodeOptions(processNumber) {
  return request({
    url: '/work/flawpending/getXcNodeOptions',
    method: 'get',
    params: {
      processNumber
    }
  })
}

/**
 * 获取质量瑕疵数量
 *
 */
export function getFlawpendingCount() {
  return request({
    url: '/work/flawpending/count',
    method: 'get'
  })
}
