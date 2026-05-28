import request from '@//utils/request'

/**
 * 根据fileKey获取cvm-s3文件路径
 * @param data
 * @returns {*}
 */
// eslint-disable-next-line import/prefer-default-export
export async function getCvmAwsUrl(fileKey) {
  return await request({
    url: '/file/aws-s3/url/cvm',
    method: 'get',
    params: { fileKey }
  })
}
export function getFileUrl(query) {
    return request({
        url: '/file/aws-s3/previews',
        method: 'get',
        params: query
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
