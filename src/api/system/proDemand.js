import request from '@/utils/request'

// 查询业务需求列表
export function listProDemand(query) {
  return request({
    url: '/fop-system/proDemand/list',
    method: 'get',
    params: query
  })
}

// 获取业务需求全量数据
export function listAllProDemand() {
  return request({
    url: '/fop-system/proDemand/listAll',
    method: 'get'
  })
}

// 查询业务需求详细
export function getProDemand(id) {
  return request({
    url: '/fop-system/proDemand/' + id,
    method: 'get'
  })
}

// 新增业务需求
export function addProDemand(data) {
  return request({
    url: '/fop-system/proDemand',
    method: 'post',
    data: data
  })
}

// 修改业务需求
export function updateProDemand(data) {
  return request({
    url: '/fop-system/proDemand',
    method: 'put',
    data: data
  })
}

// 删除业务需求
export function delProDemand(id) {
  return request({
    url: '/fop-system/proDemand/' + id,
    method: 'delete'
  })
}



// 新增需求信息
export function addTrans(form, idList) {
  return request({
    url: `/fop-system/RpaMonitor/tranDemand/${idList}`,
    method: 'post',
    data: form
  })
}

// 文件上传
export function fileAdd(data) {
  return request({
    url: '/fop-system/proDemand/fileAdd',
    method: 'post',
    data: data
  })
}

//删除文件
export function delFile(id) {
  return request({
    url: `/fop-system/proDemand/delFile/${id}`,
    method: 'get'
  })
}

//获取所有的项目名称和项目code
export function getProjectListInfos() {
  return request({
    url: `/fop-system/proDemand/getProjectListInfos`,
    method: 'get'
  })
}