package cn.wilmar.mdm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapInvoiceCond;

import java.util.List;

/**
* @author xinpu
* @description 针对表【mdm_sap_invoice_cond(销售发票定价)】的数据库操作Service
* @createDate 2025-09-19 16:40:07
*/
public interface IMdmSapInvoiceCondService extends IService<MdmSapInvoiceCond> {
    /**
     * @Description 根据系统发票号清单删除销售发票定价数据
     * @param vbelnList 系统发票号清单
     * @return int
     * @Author xinpu
     * @Date 2025-09-23 9:20
     */
    int delete(List<String> vbelnList);
    
    /**
     * @Description 批量保存销售发票定价数据
     * @param list 销售发票定价数据
     * @return int
     * @Author xinpu
     * @Date 2025-09-23 9:20
     */
    int saveOrUpdate(List<MdmSapInvoiceCond> list);
}
