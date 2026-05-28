import request from '@/utils/request'

// 查询任务池派单列表
export function listEpmpending(query) {
  return request({
    url: '/work/epmpending/list',
    method: 'get',
    params: query
  })
}

// 查询任务池派单列表(去重）
export function listturnover(query) {
  return request({
    url: '/work/epmpending/listturnover',
    method: 'get',
    params: query
  })
}

// 根据documentNumber和pushTimes查询单据信息
export function getEpmpendingByDocumentNumber(documentNumber, pushTimes) {
  return request({
    url: `/work/epmpending/${documentNumber}/${pushTimes}`,
    method: 'get'
  })
}

// 根据documentNumber查询单据信息(瑕疵待办用)
export function getByDocumentNumberFlaw(documentNumber) {
  return request({
    url: `/work/epmpending/flaw/${documentNumber}`,
    method: 'get'
  })
}

// 查询任务池派单详细
export function getEpmpending(id) {
  return request({
    url: `/work/epmpending/${id}`,
    method: 'get'
  })
}

// 跳转作业监控
export function getDatas(param1, param2, param3, param4, param5, param6) {
  return request({
    url: `/work/epmpending/getDatas?param1=${param1}&param2=${param2}&param3=${param3}&param4=${param4}&param5=${param5}&param6=${param6}`,
    method: 'get'
  })
}

// 新增任务池派单
export function addEpmpending(data) {
  return request({
    url: '/work/epmpending',
    method: 'post',
    data
  })
}

// 修改任务池派单
export function updateEpmpending(data) {
  return request({
    url: '/work/epmpending',
    method: 'put',
    data
  })
}

// 删除任务池派单
export function delEpmpending(id) {
  return request({
    url: `/work/epmpending/${id}`,
    method: 'delete'
  })
}

// 获取bi跳转
export function getPowerUrl(reportNo) {
  return request({
    url: `/work/epmpending/getPowebiUrl/${reportNo}`,
    method: 'get'
  })
}

// 获取单据跳转EPM的url
export function getDocuEpmUrl(documentNumber, isApprove, pushTimes) {
  return request({
    url: `/work/epmpending/documentEpmUrl/${documentNumber}/${pushTimes}/${isApprove}`,
    method: 'get'
  })
}

export function getdocumentEreUrl(documentNumber, isApprove, pushTimes) {
  return request({
    url: `/work/epmpending/documentEreUrl/${documentNumber}/${pushTimes}/${isApprove}`,
    method: 'get'
  })
}

// 获取会计凭证跳转EPM的url
export function getAccTreatEpmUrl(documentNumber) {
  return request({
    url: `/work/epmpending/accTreatEpmUrl/${documentNumber}`,
    method: 'get'
  })
}

// 获取会计凭证跳转EPM的url
export function getCvm1ResultUrl(documentNumber, pushTimes) {
  return request({
    url: `/work/epmpending/cvm1ResultUrl/${documentNumber}/${pushTimes}`,
    method: 'get'
  })
}

// 提交审核结果(v2)
export function commitAuditResult(data, documentNumber, pushTimes) {
  return request({
    url: `/work/epmpending/commit/${documentNumber}/${pushTimes}`,
    method: 'post',
    data
  })
}

// 提交审核结果(v1)
export function commitAuditResultV1(data, documentNumber, pushTimes) {
  return request({
    url: `/work/epmpending/commit/v1/${documentNumber}/${pushTimes}`,
    method: 'post',
    data
  })
}

// 提交审核结果(v1)3.0
export function commitCheckPointNew(data, documentNumber, pushTimes) {
  return request({
    url: `/work/epmpending/commitNew/v1/${documentNumber}/${pushTimes}`,
    method: 'post',
    data
  })
}

// 提交审核结果至EPM
export function commitAuditResultToEpm() {
  return request({
    url: '/work/epmpending/commitEpm',
    method: 'post'
  })
}

// 手动触发智能审核
export function doAudit() {
  return request({
    url: `/work/epmpending/auditConfirm`,
    method: 'post'
  })
}

// 获取单据原始附件
export function getOriginUrls(documentNumber, pushTimes) {
  return request({
    url: `/work/epmpending/origin/${documentNumber}/${pushTimes}`,
    method: 'get'
  })
}

//
export function commitByHand(data, documentNumber) {
  return request({
    url: `/work/epmpending/commit/byHand/${documentNumber}`,
    method: 'post',
    data
  })
}

export function commitBillFlag(data) {
  return request({
    url: `/work/epmpending/bill-flag`,
    method: 'post',
    data
  })
}

// 模拟定时任务（推送结果给epm）
export function commitEpmJob() {
  return request({
    url: `/work/epmpending/commitEpmJob`,
    method: 'get'
  })
}

// 转单
export function transDocument(param) {
  return request({
    url: `/work/epmpending/trans`,
    method: 'post',
    data: {
      transDocumentList: param.transDocumentList,
      userCode: param.userCode
    }
  })
}

// 转单
export function handleDocumentToManual(epmpendingId) {
  return request({
    url: `/work/epmpending/documentToManual/${epmpendingId}`,
    method: 'post'
  })
}

// 单个通知审核
export function confirmAuditSingle(epmpendingId) {
  return request({
    url: `/work/epmpending/auditConfirmSingle/${epmpendingId}`,
    method: 'post'
  })
}

// 单个推送EPM
export function confirmEpmSingle(epmpendingId) {
  return request({
    url: `/work/epmpending/commitEpmSingle/${epmpendingId}`,
    method: 'post'
  })
}

// 重推epm审批结果
export function repushDocument(data) {
  return request({
    url: `/work/epmpending/repush`,
    method: 'post',
    data
  })
}

// foc附件上传
export function fileSave(data, documentNumber, pushTimes) {
  return request({
    url: `/work/epmpendinginfo/fileSave/${documentNumber}/${pushTimes}`,
    method: 'post',
    data
  })
}

export function getFocFileByDocumentNumber(documentNumber) {
  return request({
    url: `/work/epmpendinginfo/foc/${documentNumber}`,
    method: 'get'
  })
}

export function getEpmContractFileByDocumentNumber(documentNumber, pushTimes) {
  return request({
    url: `/work//EpmpendingContractInfo/foc/${documentNumber}/${pushTimes}`,
    method: 'get'
  })
}

export function getEpmContractNumber(documentNumber, pushTimes) {
  return request({
    url: `/work/EpmpendingContractInfo/number/${documentNumber}/${pushTimes}`,
    method: 'get'
  })
}

export function getEpmFileByDocumentNumber(documentNumber, pushTimes) {
  return request({
    url: `/work/epmpendingEpmFile/foc/${documentNumber}/${pushTimes}`,
    method: 'get'
  })
}

export function getEpmNumber(documentNumber, pushTimes) {
  return request({
    url: `/work/epmpendingEpmFile/number/${documentNumber}/${pushTimes}`,
    method: 'get'
  })
}

export function getTime(documentNumber, pushTimes) {
  return request({
    url: `/work/epmpending/time/${documentNumber}/${pushTimes}`,
    method: 'get'
  })
}
export function delFile(id) {
  return request({
    url: `/work/epmpendinginfo/delFile/${id}`,
    method: 'get'
  })
}

// 获取合同页面url
export function getContactUrl(url) {
  return request({
    url: `/work/epmpending/ContractUrl`,
    method: 'get',
    params: { url }
  })
}

// 生成瑕疵：{ ids } 按选中；{ startTime, endTime } 按审批完成时间范围（yyyy-MM-dd HH:mm:ss）
export function generateFlaw(data) {
  return request({
    url: '/work/epmpending/generateFlaw',
    method: 'post',
    data
  })
}

// 根据单据号查询单据信息（bizOrderNo、直接开票类型）
export function getBatchMasterOrder(documentNumber) {
  return request({
    url: '/work/epmpending/getBatchMasterOrder',
    method: 'post',
    params: { documentNumber }
  })
}

// 根据单据号查询单据信息（bizOrderNo、直接开票类型）原始业务单
export function getBatchMasterOrderByBatchNo(salesbillNoBatch, documentNumber) {
  return request({
    url: '/work/epmpending/getBatchMasterOrderByBatchNo',
    method: 'post',
    params: { salesbillNoBatch, documentNumber }
  })
}

// 获取票易通 SSO token
export function getSsoToken() {
  return request({
    url: '/work/epmpending/sso/getToken',
    method: 'post',
    // 后端自动根据当前登录用户获取邮箱/用户名后再获取 token
  })
}

/** 票易通 SaaS 完整跳转 URL；mode: sellerBill | preinvoice */
export function getPiaoyitongJumpUrl(documentNumber, pushTimes, mode = 'sellerBill') {
  return request({
    url: `/work/epmpending/piaoyitong/jumpUrl/${documentNumber}/${pushTimes}`,
    method: 'get',
    params: { mode }
  })
}

// 业务单作废（批量，接收数组）
export function bizOrderCancel(bizOrderNos, documentNumber) {
  return request({
    url: '/work/epmpending/bizOrderCancel',
    method: 'post',
    data: {
      bizOrderNos,
      documentNumber
    }
  })
}
