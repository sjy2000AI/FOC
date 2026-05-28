package com.ruoyi.system.service;

import com.ruoyi.system.api.domain.MdmVendorBukrs;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.domain.vo.mdm.MuleResultVendorBukrsVO;

import java.util.List;

/**
* @author guofeng5
* @description 针对表【mdm_vendor_bukrs(关联方的公司 公司代码与其对应的客户和供应商编码)】的数据库操作Service
* @createDate 2024-03-09 17:13:53
*/
public interface IMdmVendorBukrsService extends IService<MdmVendorBukrs> {

    /**
     * 保存关联方客户数据
     * @param list
     * @return
     */
    int insertBatch(List<MdmVendorBukrs> list);

    /**
     * 从缓存获取关联方客户主数据
     * @return
     */
    List<MdmVendorBukrs> listAll();

    /**
     * xxlJob调用mule接口查询同步关联方客户
     */
    MuleResultVendorBukrsVO synSapVendorBukrs();
}
