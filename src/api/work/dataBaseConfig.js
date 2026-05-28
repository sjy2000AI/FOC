import request from '@/utils/request'

// 表字段管理 - 调用后端接口 执行存储过程 dynamic_alter_column_with_schema
export const manageColumn = (params) => {
  return request({
    url: '/work/db/manageColumn',
    method: 'post',
    data: params
  })
}

// 表记录管理 - 调用后端接口 执行存储过程 dynamic_manage_table_records
export const manageRecord = (params) => {
  return request({
    url: '/work/db/manageRecord',
    method: 'post',
    data: params
  })
}
