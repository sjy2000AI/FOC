import request from '@/utils/request'

// 查询抽检瑕疵生成列表
export function listQualitySamplingFlaw(query) {
  return request({
    url: '/work/qualitySamplingFlaw/list',
    method: 'get',
    params: query
  })
}

// 获取抽检瑕疵生成全量数据
export function listAllQualitySamplingFlaw() {
  return request({
    url: '/work/qualitySamplingFlaw/listAll',
    method: 'get'
  })
}

// 查询抽检瑕疵生成详细
export function getQualitySamplingFlaw(id) {
  return request({
    url: '/work/qualitySamplingFlaw/' + id,
    method: 'get'
  })
}

// 新增抽检瑕疵生成
export function addQualitySamplingFlaw(data) {
  return request({
    url: '/work/qualitySamplingFlaw',
    method: 'post',
    data: data
  })
}

// 修改抽检瑕疵生成
export function updateQualitySamplingFlaw(data) {
  return request({
    url: '/work/qualitySamplingFlaw',
    method: 'put',
    data: data
  })
}

// 删除抽检瑕疵生成
export function delQualitySamplingFlaw(id) {
  return request({
    url: '/work/qualitySamplingFlaw/' + id,
    method: 'delete'
  })
}
