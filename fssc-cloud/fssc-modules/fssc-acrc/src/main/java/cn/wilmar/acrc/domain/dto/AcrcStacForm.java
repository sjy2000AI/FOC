package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.domain.AcrcFormPaymentCollectionInvoice;
import cn.wilmar.acrc.domain.AcrcFormPaymentCollectionZk;
import cn.wilmar.acrc.domain.StacFormPayDetail;
import cn.wilmar.acrc.domain.StacFormProc;
import cn.wilmar.acrc.domain.StacFormRvDetail;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: AcrcStacForm
 * @description: 赊销客户应收清账申请
 * @author: guofeng5
 * @createAt: 2024-02-03 9:15
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-02-03 9:15
 * @comments: 赊销客户应收清账申请，主流程信息，包含RV单
 * @version: V1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AcrcStacForm", description = "赊销客户应收清账申请，主流程信息，包含RV单")
public class AcrcStacForm implements Serializable {
    @ApiModelProperty(value = "业务单号")
    private String businessId;
    @ApiModelProperty(value = "业务类型")
    private String businessType;
    @ApiModelProperty(value = "记账日期", required = true)
    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "{budat}{canNotEmpty}")
    private Date budat;
    @ApiModelProperty(value = "{凭证类型，P记账，C清账，R冲销}")
    private String voucherType;
    @ApiModelProperty(value = "清空修正金额，默认为空，为clear时，清空修正金额")
    private String clearModifyAmount;
    @ApiModelProperty(value = "申请信息")
    private StacFormProc procInfo;
    @ApiModelProperty(value = "RV单数据")
    @NotEmpty(message = "{formRvData}{canNotEmpty}")
    private List<StacFormRvDetail> rvDetailList;
    @ApiModelProperty(value = "应收明细数据")
    private List<StacFormPayDetail> payDetailList;
    @ApiModelProperty(value = "清账失败应收明细数据")
    private List<StacFormPayDetail> failStacPayDetailList;
    @ApiModelProperty(value = "清账成功应收明细数据")
    private List<StacFormPayDetail> successStacPayDetailList;
    @ApiModelProperty(value = "是否部分清账")
    private boolean partStac;

    @ApiModelProperty(value = "回款明细发票数据")
    private List<AcrcFormPaymentCollectionInvoice> invoiceList;
    @ApiModelProperty(value = "清账失败回款明细发票数据")
    private List<AcrcFormPaymentCollectionInvoice> failInvoiceList;
    @ApiModelProperty(value = "清账成功回款明细发票数据")
    private List<AcrcFormPaymentCollectionInvoice> successInvoiceList;

    //添加回款明细信息，发票信息用的也是StacFormPayDetail，本质都是发票，不再单独建结构
    @ApiModelProperty(value = "未清账回款明细获取流程账扣数据")
    private List<AcrcFormPaymentCollectionZk> zkList;
    @ApiModelProperty(value = "清账失败回款明细获取流程账扣数据")
    private List<AcrcFormPaymentCollectionZk> failZkList;
    @ApiModelProperty(value = "清账成功回款明细获取流程账扣数据")
    private List<AcrcFormPaymentCollectionZk> successZkList;
}