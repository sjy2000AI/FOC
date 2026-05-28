package com.ruoyi.system.service;

import com.ruoyi.system.domain.vo.mdm.SapSoIdoc;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.service
 * @InterfaceName: IMdmSapSoService
 * @Description: SAP销售订单服务类
 * @Author: yangmingrui
 * @CreateAt: 2024-02-02 14:42
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-02 14:42
 * @Comments: SAP销售订单服务类
 * @version: V1.0
 */
public interface IMdmSapSoService {

    /**
     * @MethodName: receiveSapSoData
     * @Description: 接收SAP销售订单数据
     * @Author: yangmingrui
     * @Date: 2024/2/2 14:44
     * @param: input
     * @return: boolean
     */
    boolean receiveSapSoData(List<SapSoIdoc> list) throws Exception;

    /**
     * @MethodName: deleteSapSoData
     * @Description: 删除SAP销售订单数据
     * @Author: yangmingrui
     * @Date: 2024/2/22 8:23
     * @param: input
     * @return: boolean
     */
    boolean deleteSapSoData(List<SapSoIdoc> list) throws Exception;
}
