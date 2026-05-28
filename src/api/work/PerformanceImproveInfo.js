import request from '@/utils/request'

// 查询绩效改进子表-阶段考核指标列表
export function listPerformanceImproveInfo(query) {
  return request({
    url: '/work/PerformanceImproveInfo/list',
    method: 'get',
    params: query
  })
}

// 获取绩效改进子表-阶段考核指标全量数据
export function listAllPerformanceImproveInfo() {
  return request({
    url: '/work/PerformanceImproveInfo/listAll',
    method: 'get'
  })
}

// 查询绩效改进子表-阶段考核指标详细
export function getPerformanceImproveInfo(id) {
  return request({
    url: '/work/PerformanceImproveInfo/' + id,
    method: 'get'
  })
}

// 新增绩效改进子表-阶段考核指标
export function addPerformanceImproveInfo(data) {
  return request({
    url: '/work/PerformanceImproveInfo',
    method: 'post',
    data: data
  })
}

// 修改绩效改进子表-阶段考核指标
export function updatePerformanceImproveInfo(data) {
  return request({
    url: '/work/PerformanceImproveInfo',
    method: 'put',
    data: data
  })
}

// 删除绩效改进子表-阶段考核指标
export function delPerformanceImproveInfo(id) {
  return request({
    url: '/work/PerformanceImproveInfo/' + id,
    method: 'delete'
  })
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

// 更新备注内容
export function updateBusinessRemark(body) {
  return request({
    url: `/work/qualitySamplingInfo/remark`,
    method: 'put',
    data: body
  })
}