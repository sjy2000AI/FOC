package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmCustomerArea;

import java.util.List;

/**
* @author zhanliangliang
* @description 针对表【mdm_customer_area(客户信贷范围视图)】的数据库操作Service
* @createDate 2024-01-15 13:09:26
*/
public interface IMdmCustomerAreaService extends IService<MdmCustomerArea> {

    /**
     * 批量新增or修改

     * @param customerAreas 客户信贷区域信息
     * @return: int
     * @author: zhanliangliang
     * @time: 2024/1/16 8:55
     */
    int saveOrUpdate(List<MdmCustomerArea> customerAreas);

    /**
     * 根据客户编码查询信贷范围信息
     * @param kunnr 客户编码
     * @return 信贷范围信息列表
     */
    List<MdmCustomerArea> selectAreaByKunnr(String kunnr);
}
