package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.MdmLoanInvoiceType;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
* @author xinpu
* @description 针对表【mdm_loan_invoice_type(CCP借贷项可开票类型)】的数据库操作Service
* @createDate 2024-02-19 14:59:13
*/

public interface IMdmLoanInvoiceTypeService extends IService<MdmLoanInvoiceType> {
    /**
     * @Description 根据销售组织查询可开票类型清单
     * @param vkorg 销售组织
     * @return java.util.Map<java.lang.String,java.util.List<cn.wilmar.diff.domain.MdmLoanInvoiceType>>
     * @Author xinpu
     * @Date 2024-02-19 15:01
     */
    Map<String, List<String>> getMdmLoanInvoiceTypeList(String vkorg);

}
