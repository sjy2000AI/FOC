package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.StacFormCreditInvoiceLoan;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
* @author xinpu
* @description 针对表【stac_form_credit_invoice_loan(红字发票订单明细表（借项信息）)】的数据库操作Mapper
* @createDate 2025-11-14 13:08:21
* @Entity cn.wilmar.acrc.domain.StacFormCreditInvoiceLoan
*/
public interface StacFormCreditInvoiceLoanMapper extends BaseMapper<StacFormCreditInvoiceLoan> {
    /**
     * @Description 根据业务单号处理行项目编码
     * @param businessId 业务单号
     */
    void handleItemNum(@Param("businessId") String businessId);
}




