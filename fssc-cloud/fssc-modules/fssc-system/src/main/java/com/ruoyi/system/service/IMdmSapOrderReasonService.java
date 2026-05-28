package com.ruoyi.system.service;

import com.ruoyi.system.api.domain.MdmSapOrderReason;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_order_reason(SAP订单原因)】的数据库操作Service
 * @createDate 2024-02-22 14:44:38
 */
public interface IMdmSapOrderReasonService extends IService<MdmSapOrderReason> {
    /**
     * @MethodName: saveOrUpdate
     * @Description: 批量更新或新增SAP订单原因
     * @Author: yangmingrui
     * @Date: 2024/2/22 14:48
     * @param: list
     * @return: int
     */
    int saveOrUpdate(List<MdmSapOrderReason> list);

    /**
     * @MethodName: getSapOrderReason
     * @Description: 查询SAP订单原因信息
     * @Author: yangmingrui
     * @Date: 2024/2/22 14:48
     * @param: filter
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapOrderReason>
     */
    List<MdmSapOrderReason> getSapOrderReason(MdmSapOrderReason filter);

    /**
     * @MethodName: delete
     * @Description:
     * @Author: yangmingrui
     * @Date: 2024/2/22 14:50
     * @param: augruList
     * @return: int
     */
    int delete(List<String> augruList);

    /**
     * @MethodName: listAll
     * @Description: 查询所有SAP订单原因
     * @Author: yangmingrui
     * @Date: 2024/2/22 14:54
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapOrderReason>
     */
    List<MdmSapOrderReason> listAll();

}
