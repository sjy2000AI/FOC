package cn.wilmar.acrc.domain;

import cn.hutool.core.annotation.Alias;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author: liuliwen
 * @Date: 2025-05-15 10:14
 * @Description: 客户未对账明细
 * @Version: 1.0
 */
@Data
@ApiModel(value = "AcrcInvAcctrecnclCstmrItem", description = "客户未对账明细")
public class AcrcInvAcctrecnclCstmrItem implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Alias("serialNum")
    @JsonProperty("serialNum")
    @ApiModelProperty("ID")
    @ExcelIgnore
    private long id;

    @ApiModelProperty("序号")
    @ExcelProperty(value = "序号")
    private long serialNo;

    @ApiModelProperty("是否超期")
    @ExcelProperty(value = "是否超期")
    private String isOverdue;

    @ApiModelProperty("是否系统异常")
    @ExcelProperty(value = "是否系统异常")
    private String isSystemException;

    @ApiModelProperty("系统异常提示")
    @ExcelProperty(value = "系统异常提示")
    private String systemExceptionPrompt;

    @ApiModelProperty("状态")
    @ExcelProperty(value = "状态")
    private String status;

    @ApiModelProperty("公司代码")
    @ExcelProperty(value = "公司代码")
    private String companyCode;

    @ApiModelProperty("公司名称")
    @ExcelProperty(value = "公司名称")
    private String companyName;

    @ApiModelProperty("销售组织代码")
    @ExcelProperty(value = "销售组织代码")
    private String salesOrganizationCode;

    @ApiModelProperty("销售组织描述")
    @ExcelProperty(value = "销售组织描述")
    private String salesOrganizationDescription;

    @ApiModelProperty("所属集团")
    @ExcelProperty(value = "所属集团")
    private String billingGroup;

    @ApiModelProperty("客户编码")
    @ExcelProperty(value = "客户编码")
    private String customerCode;

    @ApiModelProperty("客户名称")
    @ExcelProperty(value = "客户名称")
    private String customerName;

    @ApiModelProperty("结算单号")
    @ExcelProperty(value = "结算单号")
    private String settlementOrderNum;

    @ApiModelProperty("对账类型")
    @ExcelProperty(value = "对账类型")
    private String reconciliationType;

    @ApiModelProperty("送达方代码")
    @ExcelProperty(value = "送达方代码")
    private String shipToCode;

    @ApiModelProperty("送达方名称")
    @ExcelProperty(value = "送达方名称")
    private String shipToName;

    @ApiModelProperty("销售订单")
    @ExcelProperty(value = "销售订单")
    private String salesOrderNum;

    @ApiModelProperty("销售提单")
    @ExcelProperty(value = "销售提单")
    private String salesDeliveryNum;

    @ApiModelProperty("欠款总额汇总")
    @ExcelProperty(value = "欠款总额汇总")
    private BigDecimal chargebackAmountSummary;

    @ApiModelProperty("业务员")
    @ExcelProperty(value = "业务员")
    private String salesman;

    @ApiModelProperty("事业部代码")
    @ExcelProperty(value = "事业部代码")
    private String managementBusinessUnitCode;

    @ApiModelProperty("事业部描述")
    @ExcelProperty(value = "事业部描述")
    private String managementBusinessUnitDescription;

    @ApiModelProperty("UUID")
    @ExcelIgnore
    private String uuid;

    @ApiModelProperty("对账批次号")
    @ExcelIgnore
    private String accountReconcileBatchNum;

    @ApiModelProperty("门店（卖场）")
    @ExcelProperty(value = "门店（卖场）")
    private String store;

    @ApiModelProperty("收退类型")
    @ExcelProperty(value = "收退类型")
    private String receiptReturningGoodsType;

    @ApiModelProperty("收退货日期")
    @JsonFormat(pattern = "yyyy/MM/dd")
    @ExcelProperty(value = "收退货日期")
    @DateTimeFormat("yyyy/MM/dd")
    private Date receiptReturningGoodsDate;

    @ApiModelProperty("采购订单号")
    @ExcelProperty(value = "采购订单号")
    private String purchaseOrderNum;

    @ApiModelProperty("收货号")
    @ExcelProperty(value = "收货号")
    private String receiptNum;

    @ApiModelProperty("商品编号")
    @ExcelProperty(value = "商品编号")
    private String goodsNum;

    @ApiModelProperty("商品描述")
    @ExcelProperty(value = "商品描述")
    private String goodsDescription;

    @ApiModelProperty("物料号")
    @ExcelProperty(value = "物料号")
    private String materialNum;

    @ApiModelProperty("物料描述")
    @ExcelProperty(value = "物料描述")
    private String materialDescription;

    @ApiModelProperty("卖场数量")
    @ExcelProperty(value = "卖场数量")
    private BigDecimal salesFloorQuantity;

    @ApiModelProperty("计算箱数")
    @ExcelProperty(value = "计算箱数")
    private BigDecimal calculateNumBoxes;

    @ApiModelProperty("计算箱价")
    @ExcelProperty(value = "计算箱价")
    private BigDecimal calculatePriceBoxes;

    @ApiModelProperty("卖场单价")
    @ExcelProperty(value = "卖场单价")
    private String salesFloorPrice;

    @ApiModelProperty("税率")
    @ExcelProperty(value = "税率")
    private String taxRate;

    @ApiModelProperty("扣点")
    @ExcelProperty(value = "扣点")
    private String discount;

    @ApiModelProperty("未税未含扣点金额")
    @ExcelProperty(value = "未税未含扣点金额")
    private BigDecimal taxExcludedExcludeDiscount;

    @ApiModelProperty("未税含扣点金额")
    @ExcelProperty(value = "未税含扣点金额")
    private BigDecimal taxExcludedDiscount;

    @ApiModelProperty("含税未扣点金额")
    @ExcelProperty(value = "含税未扣点金额")
    private BigDecimal taxIncludedExcludeDiscount;

    @ApiModelProperty("含税含扣点金额")
    @ExcelProperty(value = "含税含扣点金额")
    private BigDecimal taxIncludedIncludeDiscount;

    @ApiModelProperty("备注")
    @ExcelProperty(value = "备注")
    private String remarks;

    @ApiModelProperty("上传人ID")
    @ExcelProperty(value = "上传人ID")
    private String uploadStaffId;

    @ApiModelProperty("上传人姓名")
    @ExcelProperty(value = "上传人姓名")
    private String uploadStaffName;

    @ApiModelProperty("上传时间")
    @JsonFormat(pattern = "yyyy/MM/dd")
    @ExcelProperty(value = "上传时间")
    @DateTimeFormat("yyyy/MM/dd")
    private Date uploadTime;

    @ApiModelProperty("来源系统")
    @ExcelProperty(value = "来源系统")
    private String sourceSystem;

    @ApiModelProperty("原价")
    @ExcelProperty(value = "原价")
    private BigDecimal primaryPrice;

    @ApiModelProperty("计量单位")
    @ExcelProperty(value = "计量单位")
    private String measurementUnit;

    @ApiModelProperty("订单类型")
    @ExcelProperty(value = "订单类型")
    private String orderType;

    @ApiModelProperty("收货数量")
    @ExcelProperty(value = "收货数量")
    private BigDecimal receiptQuantity;

    @ApiModelProperty("条码号")
    @ExcelProperty(value = "条码号")
    private String barcodeNum;

    @ApiModelProperty("业态编码")
    @ExcelProperty(value = "业态编码")
    private String businessFormatCode;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss")
    @ExcelProperty(value = "创建时间")
    @DateTimeFormat("yyyy/MM/dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty("更新时间")
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss")
    @ExcelProperty(value = "更新时间")
    @DateTimeFormat("yyyy/MM/dd HH:mm:ss")
    private Date updateTime;

    @ApiModelProperty("创建人")
    @ExcelProperty(value = "创建人")
    private String creator;

    @ApiModelProperty("更新人")
    @ExcelProperty(value = "更新人")
    private String updatePeople;

    @ApiModelProperty("物理删除标记")
    @ExcelIgnore
    private Integer isPhysicallyDeleted;

    @ApiModelProperty("增量时间戳")
    @ExcelIgnore
    private Date deltaTime;

    @ApiModelProperty("数据来源")
    @ExcelProperty(value = "数据来源")
    private String dataSource;

}
