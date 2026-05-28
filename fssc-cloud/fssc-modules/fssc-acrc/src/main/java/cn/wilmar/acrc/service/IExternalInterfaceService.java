package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.rfc.LoanInvoiceInputDTO;
import cn.wilmar.acrc.domain.rfc.LoanInvoiceOutputDetailDTO;
import com.ruoyi.common.core.domain.R;

import java.util.List;

/**
 * @Description: 外部接口服务
 * @Author: xinpu
 * @Date: 2024-04-07 18:49
 * @Version: v1.0
 **/
public interface IExternalInterfaceService {
    /**
     * @Description 创建借贷项订单
     * @param jsonBody json数据
     * @return com.ruoyi.common.core.domain.R<java.lang.String>
     * @Author xinpu
     * @Date 2024-04-07 18:51
     */
    R createYhso(String jsonBody);

    /**
     * @Description 创建系统发票
     * @param jsonBody json数据
     * @return com.ruoyi.common.core.domain.R<java.lang.String>
     * @Author xinpu
     * @Date 2024-04-07 18:51
     */
    R createYhInvoice(String jsonBody);

    /**
     * @MethodName: queryLoanInvoiceData
     * @Description: 查询借贷项要选择的系统发票信息
     * @Author: yangmingrui
     * @Date: 2025/3/6 21:42
     * @param: inputDTO 入参
     * @return: java.util.List<cn.wilmar.acrc.domain.rfc.LoanInvoiceOutputDetailDTO>
     */
    List<LoanInvoiceOutputDetailDTO> queryLoanInvoiceData(LoanInvoiceInputDTO input);

}