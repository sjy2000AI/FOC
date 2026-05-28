package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcFormNotifyInvoice;
import cn.wilmar.acrc.domain.dto.NotifyInvoiceDTO;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author guofeng5
* @description 针对表【acrc_form_notify_invoice(通知开票流程)】的数据库操作Service
* @createDate 2024-04-29 10:29:30
*/
public interface IAcrcFormNotifyInvoiceService extends IService<AcrcFormNotifyInvoice> {

    /**
     * 触发通知开票流程数据
     * @param: acrcFormNotifyInvoice
     * @return:
     */
    String triggerNotifyInvoice(AcrcFormNotifyInvoice acrcFormNotifyInvoice);

    /**
     * 按业务单号，获取通知开票流程数据信息
     * @param: businessId
     * @return:
     */
    AcrcFormNotifyInvoice queryNotifyInvoiceFormById(String businessId);

    /**
     * 按对账批次号检查开票状态
     * @param: batchNo
     * @return:
     */
    boolean checkBatchNoStatus(String batchNo);

    /**
     * 按业务单号更新备注
     * @param notifyInvoice
     */
    void updateRemarks(NotifyInvoiceDTO notifyInvoice);
}
