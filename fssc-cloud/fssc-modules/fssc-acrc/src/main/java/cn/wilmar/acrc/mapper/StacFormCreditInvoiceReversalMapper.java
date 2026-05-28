package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.StacFormCreditInvoiceReversal;
import cn.wilmar.acrc.domain.dto.redinvoice.BillingResultDto;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author xinpu
* @description 针对表【stac_form_credit_invoice_reversal(红字发票冲销明细表)】的数据库操作Mapper
* @createDate 2025-11-14 13:08:21
* @Entity cn.wilmar.acrc.domain.StacFormCreditInvoiceReversal
*/
public interface StacFormCreditInvoiceReversalMapper extends BaseMapper<StacFormCreditInvoiceReversal> {
    /**
     * @Description 根据业务单号处理行项目编码
     * @param businessId 业务单号
     */
    void handleItemNum(@Param("businessId") String businessId);

    /**
     * @Description 批量更新红字发票冲销明细的红字发票号
     * @param hanleData 待处理数据
     */
    int updateCreditInvoice(List<BillingResultDto> hanleData);
}




