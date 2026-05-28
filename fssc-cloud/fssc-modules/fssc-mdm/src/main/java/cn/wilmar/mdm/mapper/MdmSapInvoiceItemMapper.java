package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmSapInvoiceItem;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_invoice_item(订单(系统)发票明细ZSGSD021)】的数据库操作Mapper
 * @createDate 2024-01-31 17:35:19
 * @Entity com.ruoyi.system.api.domain.MdmSapInvoiceItem
 */
public interface MdmSapInvoiceItemMapper extends BaseMapper<MdmSapInvoiceItem> {

    int saveOrUpdate(List<MdmSapInvoiceItem> list);

    List<MdmSapInvoiceItem> batchQuery(List<MdmSapInvoiceItem> list);

}




