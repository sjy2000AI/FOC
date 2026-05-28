import request from '@/utils/request'

// 查询上传附件模板列表
export function listUploadInfo(query) {
  return request({
    url: '/work/uploadInfo/list',
    method: 'get',
    params: query
  })
}

// 获取上传附件模板全量数据
export function listAllUploadInfo() {
  return request({
    url: '/work/uploadInfo/listAll',
    method: 'get'
  })
}

// 查询上传附件模板详细
export function getUploadInfo(id) {
  return request({
    url: '/work/uploadInfo/' + id,
    method: 'get'
  })
}

// 新增上传附件模板
export function addUploadInfo(data) {
  return request({
    url: '/work/uploadInfo',
    method: 'post',
    data: data
  })
}

// 修改上传附件模板
export function updateUploadInfo(data) {
  return request({
    url: '/work/uploadInfo',
    method: 'put',
    data: data
  })
}

// 删除上传附件模板
export function delUploadInfo(id) {
  return request({
    url: '/work/uploadInfo/' + id,
    method: 'delete'
  })
}

export function fileAdd(data) {
  return request({
    url: '/work/uploadInfo/fileAdd',
    method: 'post',
    data
  })
}

// 下载电子档案
export function filedownload(data) {
  return request({
    url: '/file/aws-s3/download',
    responseType: 'blob',
    method: 'post',
    data
  })
}

//获取瑕疵模板
export function getUploadFileByType(type) {
  return request({
    url: `/work/uploadInfo/type/${type}`,
    method: 'get'
  })
}