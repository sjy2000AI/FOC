package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmVatInvoiceSummary;

import java.util.List;

/**
 * @author auto-generated
 * @description 针对表【mdm_vat_invoice_summary(SAP金税发票VAT汇总)】的数据库操作Mapper
 */
public interface MdmVatInvoiceSummaryMapper extends BaseMapper<MdmVatInvoiceSummary> {

    /**
     * 批量新增或更新金税发票VAT汇总
     *
     * @param list 汇总列表
     * @return int
     */
    int saveOrUpdate(List<MdmVatInvoiceSummary> list);

    /**
     * 根据vatnum列表删除汇总
     *
     * @param vatnumList 金税发票号列表
     * @return int
     */
    int deleteByVatnumList(List<String> vatnumList);
}
