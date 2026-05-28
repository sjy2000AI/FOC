package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.CfgCreditInvoiceMrtlAllocation;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
* @author yangmingrui
* @description 针对表【cfg_credit_invoice_mrtl_allocation(红字发票确认特殊流程物料分摊配置表)】的数据库操作Service
* @createDate 2025-11-09 09:55:36
*/
public interface ICfgCreditInvoiceMrtlAllocationService extends IService<CfgCreditInvoiceMrtlAllocation> {

    /**
     * @MethodName: getAll
     * @Description: 查询所有红字发票确认特殊流程物料分摊配置表
     * @Author: yangmingrui
     * @Date: 2025/11/9 9:57
     * @return: java.util.List<cn.wilmar.acrc.domain.CfgCreditInvoiceMrtlAllocation>
     */
    List<CfgCreditInvoiceMrtlAllocation> getAll();

    /**
     * @MethodName: getById
     * @Description: 根据id查询红字发票确认特殊流程物料分摊配置表
     * @Author: yangmingrui
     * @Date: 2025/11/9 10:20
     * @param: id
     * @return: cn.wilmar.acrc.domain.CfgCreditInvoiceMrtlAllocation
     */
    CfgCreditInvoiceMrtlAllocation getById(Long id);

    /**
     * @MethodName: saveOrUpdate
     * @Description: 保存或更新
     * @Author: yangmingrui
     * @Date: 2025/11/9 11:27
     * @param: input
     * @return: boolean
     */
    boolean saveOrUpdate(List<CfgCreditInvoiceMrtlAllocation> input);

}
