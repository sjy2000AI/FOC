package cn.wilmar.acrc.domain.vo;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: XforceFinancialDataVO
 * @Description: 云砺财务数据VO
 * @Author: yangmingrui
 * @CreateAt: 2024-08-14 15:49
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-08-14 15:49
 * @Comments: 包含云砺财务相关所有基础数据
 * @version: V1.0
 */
@ApiModel(value = "客户财务数据", description = "包含云砺抓取的财务相关所有基础数据")
@Data
public class XforceFinancialDataVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "TransId", notes = "每次传输数据唯一标识", required = true)
    @Alias("trans_id")
    @JsonProperty("trans_id")
    private String transId;


    @ApiModelProperty(value = "源系统", notes = "来源系统缩写", required = true, example = "EMT")
    @Alias("source_sys_id")
    @JsonProperty("source_sys_id")
    private String sourceSysId;

    @ApiModelProperty(value = "创建时间", notes = "即传输时间", required = true, example = "2024-05-30 15:28:39")
    @Alias("createTime")
    @JsonProperty("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty(value = "收货单", notes = "收货单数据")
    @Alias("goodsReceiptData")
    @JsonProperty("goodsReceiptData")
    private List<XforceGoodsReceiptVO> goodsReceiptData;

    @ApiModelProperty(value = "退货单", notes = "退货单数据")
    @Alias("returnOrderData")
    @JsonProperty("returnOrderData")
    private List<XforceReturnOrderVO> returnOrderData;

    @ApiModelProperty(value = "费用单", notes = "费用单数据")
    @Alias("expenseData")
    @JsonProperty("expenseData")
    private List<XforceExpenseVO> expenseData;

    @ApiModelProperty(value = "结算单", notes = "结算单数据")
    @Alias("settlementData")
    @JsonProperty("settlementData")
    private List<XforceSettlementVO> settlementData;

    @ApiModelProperty(value = "付款单", notes = "付款单数据")
    @Alias("paymentData")
    @JsonProperty("paymentData")
    private List<XforcePaymentVO> paymentData;

}
