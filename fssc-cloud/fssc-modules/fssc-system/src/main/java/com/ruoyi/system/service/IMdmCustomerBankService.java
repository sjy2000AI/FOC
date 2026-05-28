package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmCustomerBank;

import java.util.List;

/**
* @author zhanliangliang
* @description 针对表【mdm_customer_bank(客户银行视图)】的数据库操作Service
* @createDate 2024-01-15 13:09:26
*/
public interface IMdmCustomerBankService extends IService<MdmCustomerBank> {

    /**
     * 批量新增or更新方法

     * @param customerBanks 客户银行信息
     * @return: int
     * @author: zhanliangliang
     * @time: 2024/1/16 15:23
     */
    int saveOrUpdate(List<MdmCustomerBank> customerBanks);

    /**
     * 根据客户编码查询银行信息
     * @param kunnr 客户编码
     * @return 银行信息列表
     */
    List<MdmCustomerBank> selectBankByKunnr(String kunnr);
}
