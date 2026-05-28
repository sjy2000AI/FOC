package cn.wilmar.acrc.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Author: liuliwen
 * @Date: 2025-05-15 10:14
 * @Description: 客户未对账明细查询条件
 * @Version: 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AcrcInvAcctrecnclCstmrReq implements Serializable {

    //当前页码
    private Integer pageNo;

    //每页数量
    private Integer pageSize;

    //当前用户
    private String ad;

    //是否显示总数
    private boolean showTotal;

    //序号
    private Long serialNum;

    //是否超期
    private String isOverdue;

    //是否系统异常
    private String isSystemException;

    //系统异常提示
    private String systemExceptionPrompt;

    //状态
    private String status;

    //公司代码
    private String companyCode;

    //公司名称
    private String companyName;

    //销售组织代码
    private String salesOrganizationCode;

    //销售组织描述
    private String salesOrganizationDescription;

    //所属集团
    private String billingGroup;

    //客户编码
    private String customerCode;

    //客户名称
    private String customerName;

    //结算单号
    private String settlementOrderNum;

    //对账类型
    private String reconciliationType;

    //送达方代码
    private String shipToCode;

    //送达方名称
    private String shipToName;

    //销售订单"
    private String salesOrderNum;

    //销售提单
    private String salesDeliveryNum;

    //欠款总额汇总
    private BigDecimal chargebackAmountSummary;

    //业务员
    private String salesman;

    //事业部代码
    private String managementBusinessUnitCode;

    //事业部描述
    private String managementBusinessUnitDescription;

    //UUID
    private String uuid;

    //对账批次号
    private String accountReconcileBatchNum;

    //门店（卖场）
    private String store;

    //收退类型
    private String receiptReturningGoodsType;

    //收退货日期
    private String receiptReturningGoodsDate;

    //采购订单号
    private String purchaseOrderNum;

    //收货号
    private String receiptNum;

    //商品编号
    private String goodsNum;

    //商品描述
    private String goodsDescription;

    //物料号
    private String materialNum;

    //物料描述
    private String materialDescription;

    //卖场数量
    private BigDecimal salesFloorQuantity;

    //计算箱数
    private BigDecimal calculateNumBoxes;

    //计算箱价
    private BigDecimal calculatePriceBoxes;

    //卖场价格
    private String salesFloorPrice;

    //税率
    private String taxRate;

    //扣点
    private String discount;

    //未税未含扣点金额
    private BigDecimal taxExcludedExcludeDiscount;

    //未税含扣点金额
    private BigDecimal taxExcludedDiscount;

    //含税未扣点金额
    private BigDecimal taxIncludedExcludeDiscount;

    //含税含扣点金额
    private BigDecimal taxIncludedIncludeDiscount;

    //备注
    private String remarks;

    //上传人ID
    private String uploadStaffId;

    //上传人姓名
    private String uploadStaffName;

    //上传时间
    private String uploadTime;

    //来源系统
    private String sourceSystem;

    //原价
    private BigDecimal primaryPrice;

    //计量单位
    private String measurementUnit;

    //订单类型
    private String orderType;

    //收货数量
    private BigDecimal receiptQuantity;

    //条码号
    private String barcodeNum;

    //业态编码
    private String businessFormatCode;

    //创建时间
    private String createTime;

    //更新时间
    private String updateTime;

    //创建人
    private String creator;

    //更新人
    private String updatePeople;

    //物理删除标记
    private Integer isPhysicallyDeleted;

    //增量时间戳
    private String deltaTime;

    //是否删除
    private String deleteFlag;

    //对账状态
    private String accountReconcileStatus;


}
