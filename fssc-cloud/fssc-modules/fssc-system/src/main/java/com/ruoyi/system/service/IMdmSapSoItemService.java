package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapSoItem;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_so_item(销售订单行项目ZSGSD011)】的数据库操作Service
 * @createDate 2024-03-07 11:28:00
 */
public interface IMdmSapSoItemService extends IService<MdmSapSoItem> {

    /**
     * @MethodName: saveOrUpdate
     * @Description: 批量保存或更新SAP销售订单行项目信息
     * @Author: yangmingrui
     * @Date: 2024/3/7 14:01
     * @param: list
     * @return: int
     */
    int saveOrUpdate(List<MdmSapSoItem> list);

    /**
     * @MethodName: getSapSoItem
     * @Description: 查询SAP销售订单行项目信息
     * @Author: yangmingrui
     * @Date: 2024/3/7 14:02
     * @param: filter
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapSoItem>
     */
    List<MdmSapSoItem> getSapSoItem(MdmSapSoItem filter);

    /**
     * @MethodName: delete
     * @Description: 删除销售订单行项目信息
     * @Author: yangmingrui
     * @Date: 2024/3/7 14:03
     * @param: vbelnList
     * @return: int
     */
    int delete(List<String> vbelnList);

    /**
     * @MethodName: getSapSoItemByList
     * @Description: 根据VbelnList查询销售订单行项目信息
     * @Author: yangmingrui
     * @Date: 2024/3/24 14:12
     * @param: vbelnList
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapSoItem>
     */
    List<MdmSapSoItem> getSapSoItemByList(List<String> vbelnList);

    /**
     * 根据订单号查询项目列表
     *
     * @param vbeln 订单号
     * @return 订单项目列表
     */
    List<MdmSapSoItem> selectByVbeln(String vbeln);

}
