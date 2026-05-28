// 费用行
import request from '@/utils/request'

// 根据documentNumber+itemNo查询
// eslint-disable-next-line import/prefer-default-export
export function getExpenseLineInfo(documentNumber, itemNo, pushTimes) {
  return request({
    url: `/work/ResultExpenseline/itemNo/${documentNumber}/${itemNo}/${pushTimes}`,
    method: 'get'
  })
}
