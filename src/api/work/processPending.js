import request from '@/utils/request'

// 查询流程异常待办列表
export function listProcessPending(query) {
  return request({
    url: '/work/processPending/list',
    method: 'get',
    params: query
  })
}

// 获取流程异常待办全量数据
export function listAllProcessPending() {
  return request({
    url: '/work/processPending/listAll',
    method: 'get'
  })
}

// 查询流程异常待办详细
export function getProcessPending(id) {
  return request({
    url: '/work/processPending/' + id,
    method: 'get'
  })
}

// 新增流程异常待办
export function addProcessPending(data) {
  return request({
    url: '/work/processPending',
    method: 'post',
    data: data
  })
}

// 修改流程异常待办
export function updateProcessPending(data) {
  return request({
    url: '/work/processPending',
    method: 'put',
    data: data
  })
}

// 删除流程异常待办
export function delProcessPending(id) {
  return request({
    url: '/work/processPending/' + id,
    method: 'delete'
  })
}

// 获取跳转EPM的url
export function getEpmUrl(ownerId, applyNumber, processExceptionType) {
  return request({
    url: `/work/processPending/EpmUrl/${ownerId}/${applyNumber}/${processExceptionType}`,
    method: 'get'
  })
}

// 获取单据跳转EPM的url
export function getDocuEpmUrl(documentNumber) {
  return request({
    url: `/work/processPending/documentEpmUrl/${documentNumber}`,
    method: 'get'
  })
}

// 初始化根据单据过滤有权限的人员
export function filterUsers(myDept) {
  return request({
    url: `/work/processPending/filter/user`,
    method: 'post',
    data: myDept
  })
}

// 转单
export function transDocument(param) {
  return request({
    url: `/work/processPending/trans/direct`,
    method: 'post',
    data: {
      transDocumentList: param.transDocumentList,
      userCode: param.userCode
    }
  })
}