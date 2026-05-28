package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.DiffFormLoan;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.domain.R;

import java.util.List;

/**
 * @author xinpu
 * @description 针对表【diff_form_loan(借贷项抬头/明细信息;dz08,dz09借贷项抬头/明细信息)】的数据库操作Service
 * @createDate 2024-03-07 10:55:29
 */
public interface IDiffFormLoanService extends IService<DiffFormLoan> {
    /**
     * @Description 查询借贷项凭证不为空的借贷项数据
     * @param businessId 业务单号
     * @return java.util.List<cn.wilmar.diff.domain.DiffFormLoan>
     * @Author xinpu
     * @Date 2024-03-07 11:35
     */
    List<DiffFormLoan> searchSendYhsoData(String businessId);

    /**
     * @Description 查询借贷项凭证不为空且开票凭证为空的待发票数据
     * @param businessId 业务单号
     * @return java.util.List<cn.wilmar.diff.domain.YhInvoiceVbeln>
     * @Author xinpu
     * @Date 2024-03-07 11:38
     */
    List<DiffFormLoan> searchSendYhInvoiceData(String businessId);

    /**
     * @Description 检查并推送SAP生成借贷项和系统发票
     * @param businessId 业务单号
     * @return com.ruoyi.common.core.domain.R<java.lang.Boolean>
     * @Author xinpu
     * @Date 2024-03-21 10:35
     */
    R sentToSap(String businessId);

    /**
     * @Description 创建借贷项凭证
     * @param businessId 业务单号
     * @return com.ruoyi.common.core.domain.R
     * @Author xinpu
     * @Date 2024-04-26 14:26
     */
    R createYhso(String businessId);

    /**
     * @Description 创建系统发票
     * @param businessId 业务单号
     * @return com.ruoyi.common.core.domain.R
     * @Author xinpu
     * @Date 2024-04-26 14:26
     */
    R createYhInvoice(String businessId);

}
