package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.AcrcFormSettlementInvoice;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_settlement_invoice(云砺财务基础数据-结算单发票清单)】的数据库操作Mapper
 * @createDate 2024-08-20 22:12:04
 * @Entity cn.wilmar.acrc.domain.AcrcFormSettlementInvoice
 */
public interface AcrcFormSettlementInvoiceMapper extends BaseMapper<AcrcFormSettlementInvoice> {

    /**
     * @MethodName: coverData
     * @Description: 覆盖数据
     * @Author: yangmingrui
     * @Date: 2024/8/21 14:31
     * @param: list
     * @return: int
     */
    int coverData(List<AcrcFormSettlementInvoice> list);

}




