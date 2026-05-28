package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.StacFormHkInvoice;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author guofeng5
* @description 针对表【stac_form_hk_invoice(卖场对账数据—回款发票)】的数据库操作Mapper
* @createDate 2024-01-30 11:14:52
* @Entity cn.wilmar.acrc.domain.StacFormHkInvoice
*/
public interface StacFormHkInvoiceMapper extends BaseMapper<StacFormHkInvoice> {

    /**
     * @MethodName: updateBatch
     * @Description: 批量更新回款发票
     * @Author: guof
     * @Date: 2024年2月1日08:57:35
     * @param: list
     * @return: int
     */
    int updateBatch (List<StacFormHkInvoice> list);

    int updateInvoiceBatch(List<StacFormHkInvoice> list);

    /**
     * @MethodName: queryHkInvoiceForStac
     * @Description: 清账流程查询系统发票信息
     * @Author: yangmingrui
     * @Date: 2024/11/19 16:31
     * @param: vkorg
     * @param: kunnr
     * @return: java.util.List<cn.wilmar.acrc.domain.StacFormHkInvoice>
     */
    List<StacFormHkInvoice> queryHkInvoiceForStac(@Param("vkorg") String vkorg, @Param("kunnr") String kunnr);

}




