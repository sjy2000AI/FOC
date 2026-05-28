package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.StacFormCreditInvoiceContractFee;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
* @author xinpu
* @description 针对表【stac_form_credit_invoice_contract_fee(红字发票合同费用明细表)】的数据库操作Mapper
* @createDate 2025-11-14 13:08:21
* @Entity cn.wilmar.acrc.domain.StacFormCreditInvoiceContractFee
*/
public interface StacFormCreditInvoiceContractFeeMapper extends BaseMapper<StacFormCreditInvoiceContractFee> {
    /**
     * @Description 根据业务单号处理行项目编码
     * @param businessId 业务单号
     */
    void handleItemNum(@Param("businessId") String businessId);
}




