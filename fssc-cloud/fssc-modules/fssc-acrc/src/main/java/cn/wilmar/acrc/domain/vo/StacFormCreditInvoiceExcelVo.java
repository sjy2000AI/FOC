package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.domain.StacFormCreditInvoiceContractFee;
import cn.wilmar.acrc.domain.StacFormCreditInvoiceDeduction;
import cn.wilmar.acrc.domain.StacFormCreditInvoiceLoan;
import cn.wilmar.acrc.domain.StacFormCreditInvoiceReversal;
import com.ruoyi.common.core.domain.TableColumn;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @Description: 红字发票特殊流程导出类
 * @Author: xinpu
 * @Date: 2025-12-07 16:04
 * @Version: v1.0
 **/
@Data
@ApiModel(value = "StacFormCreditInvoiceExcelVo", description = "红字发票特殊流程导出类")
public class StacFormCreditInvoiceExcelVo {
    @ApiModelProperty("账扣信息")
    private List<StacFormCreditInvoiceDeduction> deductionData;

    @ApiModelProperty("红冲信息")
    private List<StacFormCreditInvoiceReversal> reversalData;

    @ApiModelProperty("借贷项明细信息")
    private List<StacFormCreditInvoiceLoan> loanData;

    @ApiModelProperty("合同费用记账明细")
    private List<StacFormCreditInvoiceContractFee> contractFeeData;

    @ApiModelProperty("导出的列清单")
    @Valid
    @NotEmpty(message = "导出的列清单不能为空")
    List<TableColumn> columnList;
}