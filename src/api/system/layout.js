import request from '@//utils/request'

// 获取路由
export function getlayout(layoutName) {
  return request({
    url: `/fop-system/layout/${layoutName}`,
    method: 'get'
  })
}

// 获取路由
export function saveLayoutPersonal(layoutJson, layoutName) {
  return request({
    url: `/fop-system/layout/personal/${layoutName}`,
    method: 'post',
    data: layoutJson
  })
}

export function saveLayoutDept(layoutJson, layoutName, deptId) {
  return request({
    url: `/fop-system/layout/dept/${layoutName}/${deptId}`,
    method: 'post',
    data: layoutJson
  })
}

export function delLayoutPerson(layoutName) {
  return request({
    url: `/fop-system/layout/removelayout/${layoutName}`,
    method: 'post'
  })
}
