package cn.wilmar.mdm.service;

import cn.wilmar.mdm.api.domain.MdmSapSaleOffice;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_sap_sale_office(SAP客户销售办事处)】的数据库操作Service
 * @createDate 2025-08-30 15:36:15
 */
public interface IMdmSapSaleOfficeService extends IService<MdmSapSaleOffice> {

    boolean saveOrUpdateBatch(List<MdmSapSaleOffice> saleOffices);

    /**
     * 根据销售办事处编码获取销售办事处名称
     *
     * @param saleOffice 销售办事处编码
     * @return: java.lang.String
     * @author: zhanliangliang
     * @time: 2025/8/30 16:10
     */
    String getSaleOfficeTxt(String saleOffice);

    /**
     * 全量更新销售办事处
     *
     * @param saleOffices 销售办事处列表
     * @return: void
     * @author: zhanliangliang
     * @time: 2025/9/1 10:04
     */
    boolean fullUpdate(List<MdmSapSaleOffice> saleOffices);
}
