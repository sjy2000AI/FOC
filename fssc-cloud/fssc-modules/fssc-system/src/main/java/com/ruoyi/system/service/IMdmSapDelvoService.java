package com.ruoyi.system.service;

import com.ruoyi.system.domain.vo.mdm.SapDelvoIdoc;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.service
 * @InterfaceName: MdmSapDelvoServiceImpl
 * @Description: SAP提单服务类
 * @Author: yangmingrui
 * @CreateAt: 2024-02-04 10:13
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-04 10:13
 * @Comments: SAP提单服务类
 * @version: V1.0
 */
public interface IMdmSapDelvoService {

    /**
     * @MethodName: receiveSapDelvoData
     * @Description: 接收SAP提单数据
     * @Author: yangmingrui
     * @Date: 2024/2/18 10:03
     * @param: list
     * @return: boolean
     */
    boolean receiveSapDelvoData(List<SapDelvoIdoc> list) throws Exception;

    /**
     * @MethodName: deleteSapDelvoData
     * @Description: 删除SAP提单数据
     * @Author: yangmingrui
     * @Date: 2024/2/21 12:42
     * @param: list
     * @return: boolean
     */
    boolean deleteSapDelvoData(List<SapDelvoIdoc> list) throws Exception;

}
