package com.ruoyi.system.service;

import com.ruoyi.system.domain.vo.mdm.SapMaterialIdoc;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.service
 * @InterfaceName: IMdmSapMaterialService
 * @Description: SAP物料主数据服务接口
 * @Author: yangmingrui
 * @CreateAt: 2024-03-20 9:39
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-20 9:39
 * @Comments: SAP物料主数据服务接口
 * @version: V1.0
 */
public interface IMdmSapMaterialService {

    /**
     * @MethodName: receiveSapMaterialData
     * @Description: 接收SAP系统物料主数据idoc数据
     * @Author: yangmingrui
     * @Date: 2024/3/19 22:11
     * @param: input
     * @return: boolean
     */
    boolean receiveSapMaterialData(List<SapMaterialIdoc> list) throws Exception;

    /**
     * @MethodName: deleteSapMaterialData
     * @Description: 删除SAP系统物料主数据idoc数据
     * @Author: yangmingrui
     * @Date: 2024/3/19 22:21
     * @param: input
     * @return: boolean
     */
    boolean deleteSapMaterialData(List<SapMaterialIdoc> list) throws Exception;
}
