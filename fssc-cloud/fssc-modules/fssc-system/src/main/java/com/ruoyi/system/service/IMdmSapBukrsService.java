package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapBukrs;
import com.ruoyi.system.domain.vo.mdm.MuleResultSapBukrsVO;

import java.util.List;

/**
 * @author guofeng5
 * @description 针对表【mdm_sap_bukrs(SAP公司代码主数据)】的数据库操作Service
 * @createDate 2024-01-15 11:12:02
 */
public interface IMdmSapBukrsService extends IService<MdmSapBukrs> {

    int saveOrUpdate(List<MdmSapBukrs> list);

    /**
     * 查询所有的公司代码数据
     *
     * @param
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapBukrs>
     * @author: zhanliangliang
     * @time: 2024/2/5 16:22
     */
    List<MdmSapBukrs> listAll();

    /**
     * xxlJob调用mule接口查询公司代码主数据信息
     */
    MuleResultSapBukrsVO synMdmSapBukrs();

    /**
     * 根据过滤条件查询公司代码数据
     */
    List<MdmSapBukrs> getFilteredCompanies(String filter);
}
