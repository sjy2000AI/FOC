package com.ruoyi.system.mapper;

import cn.wilmar.acrc.api.domain.AcctFilterVO;
import com.ruoyi.system.api.domain.MdmSapInvoiceHead;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_invoice_head(订单(系统)发票抬头ZSGSD020)】的数据库操作Mapper
 * @createDate 2024-01-31 17:35:19
 * @Entity com.ruoyi.system.api.domain.MdmSapInvoiceHead
 */
public interface MdmSapInvoiceHeadMapper extends BaseMapper<MdmSapInvoiceHead> {

    /**
     * @MethodName: saveOrUpdate
     * @Description: 保存或更新SAP系统发票抬头信息
     * @Author: yangmingrui
     * @Date: 2024/2/1 17:31
     * @param: list
     * @return: int
     */
    int saveOrUpdate(List<MdmSapInvoiceHead> list);

    /**
     * @MethodName: queryUnAcctInvoice
     * @Description: 查询未对账的系统发票信息
     * @Author: yangmingrui
     * @Date: 2024/12/3 15:29
     * @param: filter
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapInvoiceHead>
     */
    List<MdmSapInvoiceHead> queryUnAcctInvoice(AcctFilterVO filter);

}




