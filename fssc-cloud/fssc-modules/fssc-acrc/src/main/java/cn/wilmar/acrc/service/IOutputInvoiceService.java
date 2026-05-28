package cn.wilmar.acrc.service;


import cn.wilmar.acrc.api.domain.InvoiceRequireDTO;

public interface IOutputInvoiceService {
    /**
     * 销项开票指令申请
     *
     * @param businessId 参数
     * @return Boolean
     */
    default Boolean invoiceInstructionApply(String businessId) {
        return true;
    }

    /**
     * 查询开票要求和业务订单号列表
     *
     * @param businessId 业务单号
     * @return Pair
     */
    InvoiceRequireDTO getRequireAndBizOrderList(String businessId);
}
