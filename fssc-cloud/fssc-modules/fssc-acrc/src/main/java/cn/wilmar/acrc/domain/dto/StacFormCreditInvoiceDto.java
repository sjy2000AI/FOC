package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.domain.StacFormCreditInvoiceContractFee;
import cn.wilmar.acrc.domain.StacFormCreditInvoiceDeduction;
import cn.wilmar.acrc.domain.StacFormCreditInvoiceLoan;
import cn.wilmar.acrc.domain.StacFormCreditInvoiceReversal;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Description: 红字发票特殊流程Dto
 * @Author: xinpu
 * @Date: 2025-11-14 13:33
 * @Version: v1.0
 **/
@ApiModel(value = "StacFormCreditInvoiceDto", description = "红字发票特殊流程Dto")
@Data
public class StacFormCreditInvoiceDto {
    @ApiModelProperty("抬头数据")
    @Valid
    @NotNull(message = "{head}{canNotEmpty}")
    private CommCcpHead headData;
    
    @ApiModelProperty("账扣信息")
    @Valid
    @NotEmpty(message = "{deduction}{canNotEmpty}")
    private List<StacFormCreditInvoiceDeduction> deductionData;
    
    @ApiModelProperty("红冲信息")
    private List<StacFormCreditInvoiceReversal> reversalData;
    
    @ApiModelProperty("借贷项明细信息")
    private List<StacFormCreditInvoiceLoan> loanData;
    
    @ApiModelProperty("合同费用记账明细")
    private List<StacFormCreditInvoiceContractFee> contractFeeData;
}