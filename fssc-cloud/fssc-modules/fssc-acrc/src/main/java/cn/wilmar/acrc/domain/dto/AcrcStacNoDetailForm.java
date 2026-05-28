package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.domain.AcrcFormPaymentCollectionInvoice;
import cn.wilmar.acrc.domain.AcrcFormPaymentCollectionZk;
import cn.wilmar.acrc.domain.StacFormPayDetail;
import cn.wilmar.acrc.domain.StacFormProc;
import cn.wilmar.acrc.domain.StacFormRvDetail;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: AcrcStacNoDetailForm
 * @description: 用于查询客户无明细清账数据
 * @author: guofeng5
 * @createAt: 2024-05-24 14:00
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-05-24 14:00
 * @comments: 用于查询客户无明细清账数据
 * @version: V1.0
 */
@Data
@ApiModel(value = "AcrcStacNoDetailForm", description = "清账流程，客户无明细业务，按组查询RV单应收明细数据")
public class AcrcStacNoDetailForm implements Serializable {
    @ApiModelProperty(value = "业务单号")
    private String businessId;
    @ApiModelProperty(value = "业务类型")
    private String businessType;
    @ApiModelProperty(value = "记账日期", required = true)
    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "{budat}{canNotEmpty}")
    private Date budat;
    @ApiModelProperty(value = "申请信息")
    private StacFormProc procInfo;
    @ApiModelProperty(value = "RV单数据")
    @NotEmpty(message = "{formRvData}{canNotEmpty}")
    private List<StacFormRvDetail> rvDetailList;
    @ApiModelProperty(value = "未清账应收明细数据")
    private List<StacFormPayDetail> payDetailList;
    @ApiModelProperty(value = "清账失败应收明细数据")
    private List<StacFormPayDetail> failStacPayDetailList;
    @ApiModelProperty(value = "清账成功应收明细数据")
    private List<StacFormPayDetail> successStacPayDetailList;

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