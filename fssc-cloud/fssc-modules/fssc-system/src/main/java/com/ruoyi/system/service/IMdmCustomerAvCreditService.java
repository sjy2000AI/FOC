package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmCustomerAvCredit;

import java.util.List;
import java.util.Map;

/**
* @author guofeng5
* @description 针对表【mdm_customer_av_credit(客户信贷范围账期控制类型关系表)】的数据库操作Service
* @createDate 2024-03-09 17:14:29
*/
public interface IMdmCustomerAvCreditService extends IService<MdmCustomerAvCredit> {

    /**
     * 生成客户信贷范围账期控制类型的key，
     * 客户号-公司代码-信贷范围-币种
     * @param bean
     * @return
     */
    String genCustomerAvCreditKey(MdmCustomerAvCredit bean);

    /**
     * 按SAP推送过来的数据查询历史推送过的记录
     * @param avCreditList
     * @return
     */
    Map<String, MdmCustomerAvCredit> queryHistoryData(List<MdmCustomerAvCredit> avCreditList);

    /**
     * 批量保存客户信贷范围账期控制类型基础数据
     * @param list
     * @return
     */
    int saveOrUpdateBatch(List<MdmCustomerAvCredit> list);

    /**
     * 按客户号+公司代码获取信贷范围及账期控制类型
     * @param kunnr
     * @param bukrs
     * @param currency
     * @return
     */
    List<MdmCustomerAvCredit> queryCustomerAvCredit(String kunnr, String bukrs, String currency);

    /**
     * @MethodName: batchQueryCustAvCredit
     * @Description: 批量查询客户信贷范围账期控制类型关系
     * @Author: yangmingrui
     * @Date: 2025-4-22 13:28:08
     * @param: input
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmCustomerAvCredit>
     */
    List<MdmCustomerAvCredit> batchQueryCustAvCredit(List<MdmCustomerAvCredit> input);

    /**
     * 根据客户编码查询账期控制类型
     * @param kunnr 客户编码
     * @return 账期控制类型列表
     */
    List<MdmCustomerAvCredit> selectAvCreditByKunnr(String kunnr);
}
