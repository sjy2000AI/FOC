package cn.wilmar.mdm.service;

import cn.wilmar.mdm.domain.SapVatInvoiceIdoc;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.mdm.service
 * @InterfaceName: IMdmVatInvoiceService
 * @Description: SAP金税发票VAT服务接口
 * @version: V1.0
 */
public interface IMdmVatInvoiceService {

    /**
     * @MethodName: receiveVatInvoiceData
     * @Description: 接收SAP金税发票VAT idoc数据
     * @param list 金税发票VAT idoc列表
     * @return boolean
     */
    boolean receiveVatInvoiceData(List<SapVatInvoiceIdoc> list) throws Exception;
}
