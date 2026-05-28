package com.ruoyi.system.service;

import com.ruoyi.system.api.domain.MdmSapSoItemCond;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_so_item_cond(销售订单定价ZSGSD013)】的数据库操作Service
 * @createDate 2024-01-31 17:35:19
 */
public interface IMdmSapSoItemCondService extends IService<MdmSapSoItemCond> {

    /**
     * @MethodName: saveOrUpdate
     * @Description: 批量保存或更新SAP订单定价信息
     * @Author: yangmingrui
     * @Date: 2024/2/2 17:08
     * @param: list
     * @return: int
     */
    int saveOrUpdate(List<MdmSapSoItemCond> list);

    /**
     * @MethodName: getSapSoItemCond
     * @Description: 查询SAP销售订单定价信息
     * @Author: yangmingrui
     * @Date: 2024/2/4 13:19
     * @param: filter
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapSoItemCond>
     */
    List<MdmSapSoItemCond> getSapSoItemCond(MdmSapSoItemCond filter);

    /**
     * @MethodName: delete
     * @Description: 删除销售订单定价信息
     * @Author: yangmingrui
     * @Date: 2024/2/21 12:37
     * @param: vbelnList
     * @return: int
     */
    int delete(List<String> vbelnList);

    /**
     * @MethodName: getSapSoItemCondByVbelnList
     * @Description: 根据VbelnList查询销售订单定价信息
     * @Author: yangmingrui
     * @Date: 2024/2/23 17:40
     * @param: vbelnList
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapSoItemCond>
     */
    List<MdmSapSoItemCond> getSapSoItemCondByVbelnList(List<String> vbelnList);

}
