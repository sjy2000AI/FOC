package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmCustomerPartner;

import java.util.List;

/**
* @author zhanliangliang
* @description 针对表【mdm_customer_partner(客户合作伙伴视图)】的数据库操作Service
* @createDate 2024-01-15 13:09:26
*/
public interface IMdmCustomerPartnerService extends IService<MdmCustomerPartner> {

    /**
     * 批量新增or更新客户合作伙伴信息

     * @param customerPartners 客户合作伙伴信息
     * @return: int
     * @author: zhanliangliang
     * @time: 2024/1/16 17:48
     */
    int saveOrUpdate(List<MdmCustomerPartner> customerPartners);

    /**
     * 根据客户编码查询合作伙伴
     * @param kunnr 客户编码
     * @return 合作伙伴列表
     */
    List<MdmCustomerPartner> selectPartnerByKunnr(String kunnr);
}
