package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.StacFormCreditInvoiceReversal;
import cn.wilmar.acrc.domain.dto.redinvoice.BillingResultDto;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author xinpu
* @description 针对表【stac_form_credit_invoice_reversal(红字发票冲销明细表)】的数据库操作Service
* @createDate 2025-11-14 13:08:21
*/
public interface IStacFormCreditInvoiceReversalService extends IService<StacFormCreditInvoiceReversal> {

    void handleItemNum(String businessId);

    /**
     * 更新红字发票冲销明细的红字发票号
     * @param hanleData 待处理数据
     */
    Boolean updateCreditInvoice(List<BillingResultDto> hanleData);
}
