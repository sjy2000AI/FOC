import request from '@/utils/request'

// 查询瑕疵导入列表
export function listFlawpendingInput(query) {
  return request({
    url: '/work/FlawpendingInput/list',
    method: 'get',
    params: query
  })
}

// 获取瑕疵导入全量数据
export function listAllFlawpendingInput() {
  return request({
    url: '/work/FlawpendingInput/listAll',
    method: 'get'
  })
}

// 查询瑕疵导入详细
export function getFlawpendingInput(id) {
  return request({
    url: '/work/FlawpendingInput/' + id,
    method: 'get'
  })
}

// 新增瑕疵导入
export function addFlawpendingInput(data) {
  return request({
    url: '/work/FlawpendingInput',
    method: 'post',
    data: data
  })
}

// 修改瑕疵导入
export function updateFlawpendingInput(data) {
  return request({
    url: '/work/FlawpendingInput',
    method: 'put',
    data: data
  })
}

// 删除瑕疵导入
export function delFlawpendingInput(data) {
  return request({
    url: '/work/FlawpendingInput/remove',
    method: 'post',
    data
  })
}

// 批量更新
export function batchUpdateFlawpendingInput(data) {
  return request({
    url: '/work/FlawpendingInput/batchUpdate',
    method: 'post',
    data
  })
}

/**
 * 提交选中的瑕疵数据进入流程
 * @param {Object} data - 提交的数据对象
 * @returns {Promise}
 */
export function submitFlawpendingInput(data) {
  return request({
    url: '/work/FlawpendingInput/submitflaw',
    method: 'post',
    data
  })
}

/**
 * 校验瑕疵数据
 * @param {Array} data - 需要校验的数据数组
 * @returns {Promise}
 */
export function validateFlawpendingInputData(data) {
  return request({
    url: '/work/FlawpendingInput/validate',
    method: 'post',
    data
  })
}

/**
 * 检查是否存在已完结的瑕疵
 * @param {Object} data - 需要检查的单条记录数据
 * @returns {Promise}
 */
export function checkExistingFinishedFlaw(data) {
  return request({
    url: '/work/FlawpendingInput/checkFinishedFlaw',
    method: 'post',
    data
  })
}

/**
 * 新的提交方法
 * @param {Object} data - 提交的数据对象
 * @returns {Promise}
 */
export function submitFlawpendingInputNew(data) {
  return request({
    url: '/work/FlawpendingInput/submitflawNew',
    method: 'post',
    data
  })
}