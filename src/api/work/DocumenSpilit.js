import request from '@/utils/request'
import {parseStrEmpty} from "@//utils/ruoyi";

// 查询分单规则列表
export function listDocumenSpilit(query) {
    return request({
        url: '/work/DocumenSpilit/list',
        method: 'get',
        params: query
    })
}

// 查询分单规则详细
export function getDocumenSpilit(id) {
    return request({
        url: `/work/DocumenSpilit/${parseStrEmpty(id)}`,
        method: 'get'
    })
}

// 新增分单规则
export function addDocumenSpilit(data) {
    return request({
        url: '/work/DocumenSpilit',
        method: 'post',
        data
    })
}

// 修改分单规则
export function updateDocumenSpilit(data) {
    return request({
        url: '/work/DocumenSpilit',
        method: 'put',
        data
    })
}

// 删除分单规则
export function delDocumenSpilit(id) {
    return request({
        url: `/work/DocumenSpilit/`+ id,
        method: 'delete'
    })
}

//
export function splitSelect() {
    return request({
        url: '/work/desc/splitSelect',
        method: 'get'
    })
}

// 执行分单逻辑
export function doSplit(_id) {
    return request({
        url: `/work/DocumenSpilit/doSplit/${_id}`,
        method: 'get'
    })
}
