package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapSoHead;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_so_head(销售订单抬头ZSGSD010)】的数据库操作Service
 * @createDate 2024-01-31 17:35:19
 */
public interface IMdmSapSoHeadService extends IService<MdmSapSoHead> {

    /**
     * @MethodName: saveOrUpdate
     * @Description: 批量更新或删除SAP销售订单抬头数据
     * @Author: yangmingrui
     * @Date: 2024/2/2 15:38
     * @param: list
     * @return: int
     */
    int saveOrUpdate(List<MdmSapSoHead> list);

    /**
     * @MethodName: getSapSoHead
     * @Description: 查询SAP销售订单抬头信息
     * @Author: yangmingrui
     * @Date: 2024/2/4 13:12
     * @param: filter
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapSoHead>
     */
    List<MdmSapSoHead> getSapSoHead(MdmSapSoHead filter) throws Exception;

    /**
     * @MethodName: delete
     * @Description: 删除销售订单抬头信息
     * @Author: yangmingrui
     * @Date: 2024/2/21 12:35
     * @param: vbelnList
     * @return: int
     */
    int delete(List<String> vbelnList);

    /**
     * @MethodName: getSapSoHeadByVbelnList
     * @Description: 根据提单号查询销售订单抬头
     * @Author: yangmingrui
     * @Date: 2024/7/30 17:52
     * @param: bolList 提单号list
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapSoHead>
     */
    List<MdmSapSoHead> getSapSoHeadByVbelnList(List<String> vbelnList);

    /**
     * 查询订单抬头列表（仅按订单号筛选）
     *
     * @param vbeln 订单号
     * @return 数据列表
     */
    List<MdmSapSoHead> selectPageList(String vbeln);
}
