package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.domain.AcrcFormPaymentCollectionHead;
import cn.wilmar.acrc.domain.AcrcFormPaymentCollectionInvoice;
import cn.wilmar.acrc.domain.AcrcFormPaymentCollectionZk;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: PaymentCollectionFormVO
 * @Description: 回款明细获取流程表单VO
 * @Author: yangmingrui
 * @CreateAt: 2026-02-05 9:55
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2026-02-05 9:55
 * @Comments: 回款明细获取流程表单VO
 * @version: V1.0
 */
@ApiModel(value = "PaymentCollectionFormVO", description = "回款明细获取流程表单VO")
@Data
public class PaymentCollectionFormVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "表头数据")
    private CommCcpHead commHead;

    @ApiModelProperty(value = "业务头数据")
    private AcrcFormPaymentCollectionHead bizHead;

    @ApiModelProperty(value = "发票列表数据")
    private List<AcrcFormPaymentCollectionInvoice> invoiceList;

    @ApiModelProperty(value = "账扣列表数据")
    private List<AcrcFormPaymentCollectionZk> zkList;

    @ApiModelProperty(value = "节点类型", notes = "后端使用，前端不需要传值")
    private String nodeType;

    @ApiModelProperty(value = "清账流程业务单据号")
    private String stacBusinessId;

    @ApiModelProperty(value = "业务单据号")
    private String businessId;

    @ApiModelProperty(value = "子流程业务单据号", notes = "和rv单的关联分组号")
    private String subProcBusid;

    @ApiModelProperty(value = "总金额", notes = "相同信贷范围下，发票金额+账扣金额（不论账扣金额是正数还是负数）")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "是否来自清账流程")
    private Boolean isFromStac;
}
