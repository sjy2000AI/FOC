import request from '@/utils/request'

// 查询EPM作业待办列表
export function listEpmpendingflow(query) {
  return request({
    url: '/work/EpmpendingFlow/list',
    method: 'get',
    params: query
  })
}

// 获取EPM作业待办全量数据
export function listAllEpmpendingflow() {
  return request({
    url: '/work/EpmpendingFlow/listAll',
    method: 'get'
  })
}

// 查询EPM作业待办详细
export function getEpmpendingflow(id) {
  return request({
    url: `/work/EpmpendingFlow/${id}`,
    method: 'get'
  })
}

// 新增EPM作业待办
export function addEpmpendingflow(data) {
  return request({
    url: '/work/EpmpendingFlow',
    method: 'post',
    data
  })
}

// 修改EPM作业待办
export function updateEpmpendingflow(data) {
  return request({
    url: '/work/EpmpendingFlow',
    method: 'put',
    data
  })
}

// 删除EPM作业待办
export function delEpmpendingflow(id) {
  return request({
    url: `/work/EpmpendingFlow/${id}`,
    method: 'delete'
  })
}

// 认领单据
export function claimDoc(query) {
  return request({
    url: `/work/EpmpendingFlow/claim`,
    method: 'get',
    params: query
  })
}

// 设置单据打开时间
export function setStartTime(documentNumber, pushTimes) {
  return request({
    url: `/work/EpmpendingFlow/starttime/${documentNumber}/${pushTimes}`,
    method: 'post'
  })
}

// 更新备注内容
export function updateRemark(body) {
  return request({
    url: `/work/EpmpendingFlow/remark`,
    method: 'put',
    data: body
  })
}


// 根据单据号查询EPM作业待办详细
export function getEpmpendingflowByDocumentNumber(documentNumber, pushTimes) {
  return request({
    url: `/work/EpmpendingFlow/documentNumber/${documentNumber}?pushTimes=${pushTimes}`,
    method: 'get'
  })
}

//作业代办获取已完成单量等
export function getCount() {
  return request({
    url: '/work/EpmpendingFlow/getCount',
    method: 'get',
  });
}

//瑕疵待办获取瑕疵单
export function getDocumentXc() {
  return request({
    url: '/work/EpmpendingFlow/getDocumentXc',
    method: 'get',
  });
}