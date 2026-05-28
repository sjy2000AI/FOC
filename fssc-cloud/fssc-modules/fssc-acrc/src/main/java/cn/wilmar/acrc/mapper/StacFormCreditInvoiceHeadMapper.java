package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.StacFormCreditInvoiceHead;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
* @author xinpu
* @description 针对表【stac_form_credit_invoice_head(红字发票特殊流程表头数据)】的数据库操作Mapper
* @createDate 2025-11-19 09:03:41
* @Entity cn.wilmar.acrc.domain.StacFormCreditInvoiceHead
*/
public interface StacFormCreditInvoiceHeadMapper extends BaseMapper<StacFormCreditInvoiceHead> {
    /**
     * @Description 计算业务金额
     * @param businessId 业务单号
     */
    void countBusinessAmount(@Param("businessId") String businessId);

}




