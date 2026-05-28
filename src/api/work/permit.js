import request from '@/utils/request'

// 查询岗位权限列表
export function listPermit(query) {
  return request({
    url: '/work/permit/list',
    method: 'get',
    params: query
  })
}

// 查询岗位权限详细
export function getPermit(id) {
  return request({
    url: `/work/permit/${id}`,
    method: 'get'
  })
}
export function getByUserCode(id, keyword) {
  return request({
    url: `/work/permit/getByUserCode?id=${id}&keyword=${keyword}`,
    method: 'get'
  })
}

// 新增岗位权限
export function addPermit(data) {
  return request({
    url: '/work/permit',
    method: 'post',
    data
  })
}

// 修改岗位权限
export function updatePermit(data) {
  return request({
    url: '/work/permit',
    method: 'put',
    data
  })
}

// 删除岗位权限
export function delPermit(id) {
  return request({
    url: `/work/permit/${id}`,
    method: 'delete'
  })
}
// 删除岗位权限_主岗
export function zhuDelPermit(usercode, postcode, id) {
  return request({
    url: `/work/permit/zhu/${usercode}/${postcode}/${id}`,
    method: 'delete'
  })
}

// 保存主岗信息
export function zhuSavePermit(data) {
  return request({
    url: '/work/permit/save/zhu',
    method: 'post',
    data
  })
}

// 保存主岗信息
export function zhuSavePermitXiu(data) {
  return request({
    url: '/work/permit/save/zhu/xiu',
    method: 'post',
    data
  })
}

// 主岗跨岗交换
export function editPermit(data) {
  return request({
    url: '/work/permit/edit',
    method: 'post',
    data
  })
}

// =========================
// 基础权限信息（基本权限信息）
// =========================

// 查询某员工的基础权限信息列表
export function listBasicPermit(query) {
  return request({
    url: '/work/permit/basic/list',
    method: 'get',
    params: query
  })
}

// 新增/修改一条基础权限信息（后端按 id 是否存在做 upsert）
export function saveBasicPermit(data) {
  return request({
    url: '/work/permit/basic',
    method: 'post',
    data
  })
}

// 批量保存基础权限信息
export function saveBasicPermitBatch(data) {
  return request({
    url: '/work/permit/basic/batch',
    method: 'post',
    data
  })
}

// 删除一条基础权限信息
export function delBasicPermit(id) {
  return request({
    url: `/work/permit/basic/${id}`,
    method: 'delete'
  })
}
