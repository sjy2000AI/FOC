package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmVatInvoiceItem;

import java.util.List;

/**
 * @author auto-generated
 * @description 针对表【mdm_vat_invoice_item(SAP金税发票VAT行项目)】的数据库操作Mapper
 */
public interface MdmVatInvoiceItemMapper extends BaseMapper<MdmVatInvoiceItem> {

    /**
     * 批量新增或更新金税发票VAT行项目
     *
     * @param list 行项目列表
     * @return int
     */
    int saveOrUpdate(List<MdmVatInvoiceItem> list);

    /**
     * 根据vatnum列表删除行项目
     *
     * @param vatnumList 金税发票号列表
     * @return int
     */
    int deleteByVatnumList(List<String> vatnumList);
}
