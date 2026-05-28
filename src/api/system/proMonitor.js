import request from '@/utils/request'

// 查询机器人监控平台列表
export function listProMonitor(query) {
  return request({
    url: '/fop-system/proMonitor/list',
    method: 'get',
    params: query
  })
}

// 获取机器人监控平台全量数据
export function listAllProMonitor() {
  return request({
    url: '/fop-system/proMonitor/listAll',
    method: 'get'
  })
}

// 查询机器人监控平台详细
export function getProMonitor(projectId) {
  return request({
    url: '/fop-system/proMonitor/' + projectId,
    method: 'get'
  })
}

// 新增机器人监控平台
export function addProMonitor(data) {
  return request({
    url: '/fop-system/proMonitor',
    method: 'post',
    data: data
  })
}

// 修改机器人监控平台
export function updateProMonitor(data) {
  return request({
    url: '/fop-system/proMonitor',
    method: 'put',
    data: data
  })
}

// 删除机器人监控平台
export function delProMonitor(projectId) {
  return request({
    url: '/fop-system/proMonitor/' + projectId,
    method: 'delete'
  })
}

// 文件上传
export function fileAdd(data) {
  return request({
    url: '/fop-system/proMonitor/fileAdd',
    method: 'post',
    data: data
  })
}

//删除文件
export function delFile(id) {
  return request({
    url: `/fop-system/proMonitor/delFile/${id}`,
    method: 'get'
  })
}

//获取全量项目名称和项目code
export function getprojects() {
  return request({
    url: `/fop-system/proMonitor/getprojects`,
    method: 'get'
  })
}

//动态获取对应项目轮次信息
export function listSelectProInfo(params) {
  return request({
    url: '/fop-system/proMonitor/listSelectProInfo',
    method: 'get',
    params
  });
}

//动态获取对应项目轮次信息的详细信息用于展示
export function listSelectNodeDetail(params) {
  return request({
    url: '/fop-system/proMonitor/listSelectNodeDetail',
    method: 'get',
    params
  });
}

// 提交用户维护数据
export function submitUserMaintain(data) {
  return request({
    url: '/fop-system/proMonitor/submitUserMaintain',
    method: 'post',
    data: data
  });
}