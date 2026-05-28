package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmSapInvoiceCond;

import java.util.List;

/**
* @author xinpu
* @description 针对表【mdm_sap_invoice_cond(销售发票定价)】的数据库操作Mapper
* @createDate 2025-09-19 16:40:07
* @Entity com.ruoyi.system.api.domain.MdmSapInvoiceCond
*/
public interface MdmSapInvoiceCondMapper extends BaseMapper<MdmSapInvoiceCond> {

    /**
     * @Description 批量保存销售发票定价数据
     * @param list 销售发票定价数据
     * @return int
     * @Author xinpu
     * @Date 2025-09-23 9:20
     */
    int saveOrUpdate(List<MdmSapInvoiceCond> list);
}




