package cn.wilmar.acrc.service;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.SapIdocStatusData;

import java.util.List;

/**
 * @Description: 回写借贷项凭证服务
 * @Author: xinpu
 * @Date: 2024-04-26 14:15
 * @Version: v1.0
 **/
public interface IWriteBackLoanVoucherService {
    /**
     * @Description 回写借贷项和系统发票创建结果
     * @param data 借贷项或系统发票数据
     * @return com.ruoyi.common.core.domain.R<java.lang.Boolean>
     * @Author xinpu
     * @Date 2024-03-26 9:26
     */
    R writeBackLoanData(List<SapIdocStatusData> data);

    /**
     * @Description 处理回写借贷项创建结果
     * @param data 结果
     * @return java.lang.String
     * @Author xinpu
     * @Date 2024-08-21 18:02
     */
    String handleWriteBackLoanData(List<SapIdocStatusData> data);

    /**
     * @Description 回写借贷项和系统发票创建结果
     * @param data 借贷项或系统发票数据
     * @return com.ruoyi.common.core.domain.R<java.lang.Boolean>
     * @Author xinpu
     * @Date 2024-03-26 9:26
     */
    R writeBackInvoiceData(List<SapIdocStatusData> data);

    /**
     * @Description 处理回写系统发票创建结果
     * @param data 结果
     * @return java.lang.String
     * @Author xinpu
     * @Date 2024-08-21 18:02
     */
    String handleWriteBackInvoiceData(List<SapIdocStatusData> data);

    /**
     * @Description 更新回写批次状态
     * @param businessId 业务单号
     * @return void
     * @Author xinpu
     * @Date 2024-07-05 9:44
     */
    void updateBackBatchFlag(String businessId);

    /**
     * @Description 处理借贷项对账数据回写对账平台
     * @param businessId 业务单号
     * @return com.ruoyi.common.core.domain.R
     * @Author xinpu
     * @Date 2024-07-05 9:44
     */
    R handleWriteBackBatch(String businessId);
}