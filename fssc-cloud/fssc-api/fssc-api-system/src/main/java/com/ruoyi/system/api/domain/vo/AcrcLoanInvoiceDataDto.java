package com.ruoyi.system.api.domain.vo;

import com.ruoyi.system.api.domain.MdmSapInvoiceHead;
import com.ruoyi.system.api.domain.MdmSapInvoiceItem;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Description: 借贷项系统发票对账数据封装类
 * @Author: xinpu
 * @Date: 2024-07-02 1:14
 * @Version: v1.0
 **/
@Data
public class AcrcLoanInvoiceDataDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 系统发票号
     */
    private String vbeln;
    /**
     * 系统发票头数据
     */
    private MdmSapInvoiceHead invoiceHead;
    /**
     * 系统发票行项目数据
     */
    private List<MdmSapInvoiceItem> invoiceItems;

}