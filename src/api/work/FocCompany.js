import request from '@/utils/request'

// 查询上线企业列表
export function listFocCompany(query) {
  return request({
    url: '/work/company/list',
    method: 'get',
    params: query
  })
}

// 获取上线企业全量数据
export function listAllFocCompany() {
  return request({
    url: '/work/company/listAll',
    method: 'get'
  })
}

// 查询上线企业详细
export function getFocCompany(id) {
  return request({
    url: '/work/company/' + id,
    method: 'get'
  })
}

// 新增上线企业
export function addFocCompany(data) {
  return request({
    url: '/work/company',
    method: 'post',
    data: data
  })
}

// 修改上线企业
export function updateFocCompany(data) {
  return request({
    url: '/work/company',
    method: 'put',
    data: data
  })
}

export function updateFocCompanyDic(data) {
  return request({
    url: '/work/company/dic',
    method: 'put',
    data: data
  })
}

// 删除上线企业
export function delFocCompany(id) {
  return request({
    url: '/work/company/' + id,
    method: 'delete'
  })
}

// 新增：查询本月申诉审批通过率（核心方法）
export function getFocCompanyMonthlyPassRate() {
  return request({
    url: '/work/company/monthlyPassRate',
    method: 'get'
  })
}

export function delFile(id) {
  return request({
    url: `/work/company/delFile/${id}`,
    method: 'get'
  })
}

// 获取跳转EPM的url
export function getEpmUrl(businessId) {
  return request({
    url: `/work/company/companyEpmUrl/${businessId}`,
    method: 'get'
  })
}

// 获取跳转EPM的url
export function getEpmReUrl(businessId) {
  return request({
    url: `/work/company/companyEpmReUrl/${businessId}`,
    method: 'get'
  })
}

// 获取批次列表
export function getflawPushTimes(documentNumber) {
  return request({
    url: '/work/qualitySamplingInfo/flawPushTimes',
    method: 'get',
    params: { documentNumber }
  });
}

// 获取瑕疵责任节点下拉选项
export function getFlawNodeOptions(flawPushTimes, documentNumber) {
  return request({
    url: '/work/qualitySamplingInfo/flawNodeOptions',
    method: 'get',
    params: {
      flawPushTimes,
      documentNumber
    }
  });
}