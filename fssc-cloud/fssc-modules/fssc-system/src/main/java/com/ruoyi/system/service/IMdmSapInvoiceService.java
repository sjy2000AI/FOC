package com.ruoyi.system.service;

import com.ruoyi.system.domain.vo.mdm.SapInvoiceIdoc;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.service.impl
 * @InterfaceName: IMdmSapInvoiceService
 * @Description: SAP系统发票服务类
 * @Author: yangmingrui
 * @CreateAt: 2024-02-02 10:09
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-02 10:09
 * @Comments: SAP系统发票服务类
 * @version: V1.0
 */
public interface IMdmSapInvoiceService {

    /**
     * @MethodName: receiveSapInvoiceData
     * @Description: 接收SAP系统发票idoc数据
     * @Author: yangmingrui
     * @Date: 2024/2/2 10:19
     * @param: input
     * @return: boolean
     */
    boolean receiveSapInvoiceData(List<SapInvoiceIdoc> list) throws Exception;

    /**
     * @MethodName: deleteSapInvoiceData
     * @Description: 删除SAP系统发票idoc数据
     * @Author: yangmingrui
     * @Date: 2024/2/21 12:50
     * @param: input
     * @return: boolean
     */
    boolean deleteSapInvoiceData(List<SapInvoiceIdoc> list) throws Exception;

}
