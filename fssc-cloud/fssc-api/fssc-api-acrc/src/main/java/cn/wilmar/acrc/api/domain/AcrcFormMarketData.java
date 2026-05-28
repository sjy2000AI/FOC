package cn.wilmar.acrc.api.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 对账平台-客户数据
 *
 * @TableName acrc_form_market_data
 */
@TableName(value = "acrc_form_market_data")
@Data
public class AcrcFormMarketData extends BaseEntity implements Serializable {


    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 单据编号/结算单号
     */
    @ApiModelProperty(value = "单据编号/结算单号")
    private String docNo;

    /**
     * 对账状态
     */
    @ApiModelProperty(value = "对账状态")
    private String acctStatus;

    /**
     * 对账批次号
     */
    @ApiModelProperty(value = "对账批次号")
    private String batchNo;

    /**
     * 结算单含税金额
     */
    @ApiModelProperty(value = "结算单含税金额")
    private BigDecimal stmtAmt;

    /**
     * 结算单核对总金额
     */
    @ApiModelProperty(value = "结算单核对总金额")
    private BigDecimal stmtTotalAmt;

    /**
     * 单据类型（收退类型）
     */
    @ApiModelProperty(value = "单据类型（收退类型）")
    private String voucherType;

    /**
     * 单据类型描述
     */
    @ApiModelProperty(value = "单据类型描述")
    private String voucherTypeTxt;

    /**
     * 门店
     */
    @ApiModelProperty(value = "门店")
    private String store;

    /**
     * 送达方
     */
    @ApiModelProperty(value = "送达方")
    private String sendTo;

    /**
     * 送达方名称
     */
    @ApiModelProperty(value = "送达方名称")
    private String sendToTxt;

    /**
     * 收退货日期
     */
    @ApiModelProperty(value = "收退货日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date rrDate;

    /**
     * 采购订单号
     */
    @ApiModelProperty(value = "采购订单号")
    private String poNo;

    /**
     * 收货号
     */
    @ApiModelProperty(value = "收货号")
    private String mrNo;

    /**
     * 商品编码
     */
    @ApiModelProperty(value = "商品编码")
    private String goods;

    /**
     * 商品名称
     */
    @ApiModelProperty(value = "商品名称")
    private String goodsTxt;

    /**
     * 物料号
     */
    @ApiModelProperty(value = "物料号")
    private String mrtl;

    /**
     * 物料描述
     */
    @ApiModelProperty(value = "物料描述")
    private String mrtlTxt;

    /**
     * 数量（卖场）
     */
    @ApiModelProperty(value = "数量（卖场）")
    private BigDecimal amount;

    /**
     * 数量（计算箱数）
     */
    @ApiModelProperty(value = "数量（计算箱数）")
    private BigDecimal amtInbox;

    /**
     * 单价（卖场）
     */
    @ApiModelProperty(value = "单价（卖场）")
    private BigDecimal price;

    /**
     * 计算箱价
     */
    @ApiModelProperty(value = "计算箱价")
    private BigDecimal priceInbox;

    /**
     * 税率
     */
    @ApiModelProperty(value = "税率")
    private String tax;

    /**
     * 折前金额（未税）
     */
    @ApiModelProperty(value = "折前金额（未税）")
    private BigDecimal priceBefDiscExtax;

    /**
     * 折后金额（未税）
     */
    @ApiModelProperty(value = "折后金额（未税）")
    private BigDecimal priceAftDiscExtax;

    /**
     * 折前金额（含税）
     */
    @ApiModelProperty(value = "折前金额（含税）")
    private BigDecimal priceBefDisc;

    /**
     * 折后金额（含税）
     */
    @ApiModelProperty(value = "折后金额（含税）")
    private BigDecimal priceAftDisc;

    /**
     * 扣点比率
     */
    @ApiModelProperty(value = "扣点比率")
    private String deductPoint;

    /**
     * sap扣点比例
     */
    @ApiModelProperty(value = "sap扣点比例")
    private BigDecimal sapDeductPoint;

    /**
     * 费用名称
     */
    @ApiModelProperty(value = "费用名称")
    private String expenseName;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String comments;

    /**
     * sap客户编号
     */
    @ApiModelProperty(value = "sap客户编号")
    private String sapCust;

    /**
     * sap销售订单
     */
    @ApiModelProperty(value = "sap销售订单")
    private String salesOrder;

    /**
     * sap提单
     */
    @ApiModelProperty(value = "sap提单")
    private String bolNo;

    /**
     * 差异金额
     */
    @ApiModelProperty(value = "差异金额")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal diffMoney;

    /**
     * 差异单价
     */
    @ApiModelProperty(value = "差异单价")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal diffPrice;

    /**
     * 差异数量
     */
    @ApiModelProperty(value = "差异数量")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal diffAmt;

    /**
     * 最小单位差异数量
     */
    @ApiModelProperty(value = "最小单位差异数量")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal diffMinAmt;

    /**
     * 差异承担方
     */
    @ApiModelProperty(value = "差异承担方")
    private String bearer;

    /**
     * 虚拟单号
     */
    @ApiModelProperty(value = "虚拟单号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String virtualNo;

    /**
     * 抓取账号
     */
    @ApiModelProperty(value = "抓取账号")
    private String fetchNo;

    /**
     * 匹配单号
     */
    @ApiModelProperty(value = "匹配单号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String matchNo;

    /**
     * 数据来源
     */
    @ApiModelProperty(value = "匹配状态(M/U/C/D)")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String sourceType;

    /**
     * 数据来源描述
     */
    @ApiModelProperty(value = "匹配状态(M:已匹配;U:未匹配;C:已取消;D:已删除)")
    @TableField(updateStrategy = FieldStrategy.IGNORED, exist = false)
    private String sourceTypeTxt;
    /**
     * 销售组织代码
     */
    @ApiModelProperty(value = "销售组织代码")
    private String salesOrg;

    /**
     * 对账状态描述
     */
    @ApiModelProperty(value = "对账状态描述")
    private String acctStatusTxt;

    /**
     * 费用单号
     */
    @ApiModelProperty(value = "费用单号")
    private String expenseNo;

    /**
     * 是否标记删除:1-是;0-否
     */
    @ApiModelProperty(value = "是否标记删除:1-是;0-否")
    private Integer isDelete;

    /**
     * 原进价金额
     */
    @ApiModelProperty(value = "原进价金额")
    private BigDecimal origPrice;

    /**
     * 促销进价金额
     */
    @ApiModelProperty(value = "促销进价金额")
    private BigDecimal promPrice;

    /**
     * 售达方代码
     */
    @ApiModelProperty(value = "售达方代码")
    private String saleTo;

    /**
     * 售达方名称
     */
    @ApiModelProperty(value = "售达方名称")
    private String saleToTxt;

    /**
     * 商联流水号
     */
    @ApiModelProperty(value = "商联流水号")
    private String slNo;

    /**
     * 标记删除原因
     */
    @ApiModelProperty(value = "标记删除原因")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String deleteReason;

    /**
     * 标记删除时间
     */
    @ApiModelProperty(value = "标记删除时间")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String deleteTime;

    /**
     * 商联卖场网站删除标记
     */
    @ApiModelProperty(value = "商联卖场网站删除标记")
    private String slDele;

    /**
     * 删除人
     */
    @ApiModelProperty(value = "删除人")
    private String deleteBy;

    /**
     * 手工备注
     */
    @ApiModelProperty(value = "手工备注")
    private String sgbz;

    /**
     * 商联数据类型：收退货结算单/折让费用
     */
    @ApiModelProperty(value = "商联数据类型：收退货结算单/折让费用")
    private String slDataType;

    /**
     * 原价
     */
    @ApiModelProperty(value = "原价")
    private BigDecimal basePrice;

    /**
     * 系统标识/来源
     */
    @ApiModelProperty(value = "系统标识/来源")
    private String sourceSysId;

    /**
     * 收货数量
     */
    @ApiModelProperty(value = "收货数量")
    private BigDecimal shsl;

    /**
     * 匹配原因
     */
    @ApiModelProperty(value = "匹配原因")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String mtchReason;

    /**
     * 匹配原因描述
     */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    @ApiModelProperty(value = "匹配原因描述")
    private String mtchReasonTxt;

    /**
     * 单号匹配原因
     */
    @ApiModelProperty(value = "单号匹配原因")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String orderMtchReason;

    /**
     * 单号匹配原因描述
     */
    @ApiModelProperty(value = "单号匹配原因描述")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String orderMtchReasonTxt;

    /**
     * 条码号
     */
    @ApiModelProperty(value = "条码号")
    private String barCode;

    /**
     * 明细汇总金额
     */
    @ApiModelProperty(value = "明细汇总金额")
    private BigDecimal sumAmount;

    /**
     * 汇总行项目uuid
     */
    @ApiModelProperty(value = "汇总行项目uuid")
    private String mergeUuid;

    /**
     * 是否是合并数据:1-是;0-否
     */
    @ApiModelProperty(value = "是否是合并数据:1-是;0-否")
    private Integer isMerge;

    /**
     * 上传人id;
     */
    @ApiModelProperty(value = "上传人id;")
    private String uploadBy;

    /**
     * 上传人姓名;
     */
    @ApiModelProperty(value = "上传人姓名;")
    private String uploadByTxt;

    /**
     * 上传时间;
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "上传时间;")
    private Date uploadTime;

    /**
     * 业态编码
     */
    @ApiModelProperty(value = "业态编码")
    private String operationType;

    /**
     * 业态描述
     */
    @ApiModelProperty(value = "业态描述")
    private String operationTypeTxt;

    /**
     * 匹配key
     */
    @ApiModelProperty(value = "匹配key")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String mtchKey;

    /**
     * 匹配方式
     */
    @ApiModelProperty(value = "匹配方式")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer mtchMode;

    /**
     * 强匹备注
     */
    @ApiModelProperty(value = "强匹备注")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String mtchReasonRemark;

    /**
     * 最小包装单位数量
     */
    @ApiModelProperty(value = "最小包装单位数量")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal minUnitNum;

    /**
     * 最小包装单位
     */
    @ApiModelProperty(value = "最小包装单位")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String minUnit;


    /*
     * 分组编码
     */
    @ApiModelProperty(value = "分组编码")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer groupNo;

    @ApiModelProperty(value = "分组号(F开头的)")
    @TableField(exist = false)
    private String group;
    
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * 临时匹配key，无法匹配流程合并时使用
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "临时物料编码，无法匹配流程物料映射用")
    private String tempMrtl;

    /**
     * 临时匹配key，无法匹配流程合并时使用
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "临时匹配key，无法匹配流程合并时使用")
    private String tempMtckKey;

    /**
     * 产线
     */
    @ApiModelProperty(value = "产线", notes = "")
    private String productLine;

    /**
     * 结算单位
     */
    @ApiModelProperty(value = "结算单位", notes = "")
    private String settlementUnit;

    /**
     * 外包装单位
     */
    @ApiModelProperty(value = "外包装单位", notes = "")
    private String packUnit;

    /**
     * 对账单位
     */
    @ApiModelProperty(value = "对账单位", notes = "")
    private String acctUnit;

    /**
     * 对账数量
     */
    @ApiModelProperty(value = "对账数量", notes = "")
    private BigDecimal acctNum;

    @ApiModelProperty(value = "不存在物料单位映射关系")
    @TableField(exist = false)
    Integer noTransRelation = 0;

    /**
     * 系统代码
     */
    @ApiModelProperty(value = "系统代码")
    private String sysCode;

    /**
     * 系统描述
     */
    @ApiModelProperty(value = "系统描述")
    private String sysTxt;

    /**
     * 事业部代码
     */
    @ApiModelProperty(value = "事业部代码")
    private String bu;

    /**
     * 事业部描述
     */
    @ApiModelProperty(value = "事业部描述")
    private String buTxt;

    /**
     * 集团
     */
    @ApiModelProperty(value = "集团")
    private String grpDesc;

    /**
     * 是否定量包装单位
     */
    @ApiModelProperty(value = "是否定量包装单位")
    private String fixedQuanPack;

    @ApiModelProperty("合同费用开始日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date contractStartDate;

    @ApiModelProperty("合同费用截止日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date contractEndDate;

    /**
     * 对账比较金额
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "对账比较金额")
    private BigDecimal balanceCompareAmount;

    /**
     * 开票批次号
     */
    @ApiModelProperty(value = "开票批次号")
    private String manualInvoiceNo;

    /**
     * 已匹配数量标记
     */
    @ApiModelProperty(value = "已匹配数量标记，0-未匹配有量差，1-已匹配无量差")
    private int matchedQuantityFlag;

    /**
     * 单边数据匹配标记
     */
    @ApiModelProperty(value = "单边数据匹配标记，0-否，1-是")
    private int matchedSingleSideFlag;

    @ApiModelProperty(value = "对账批次号生成日期")
    @TableField(exist = false)
    private Date batchDate;

    @ApiModelProperty("数量容差")
    private BigDecimal quantityTolerance;

}
