package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 人工开票-客户数据
 */
@Data
@ApiModel(description = "人工开票-客户数据")
@TableName("acrc_manual_invoice_market_data")
public class AcrcManualInvoiceMarketData implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 头部id
     */
    @ApiModelProperty(value = "head_id")
    @TableField("head_id")
    private Long headId;

    /**
     * 单据编号/结算单号
     */
    @ApiModelProperty(value = "单据编号/结算单号")
    @TableField("doc_no")
    private String docNo;

    /**
     * 对账状态
     */
    @ApiModelProperty(value = "对账状态")
    @TableField("acct_status")
    private String acctStatus;

    /**
     * 对账批次号
     */
    @ApiModelProperty(value = "对账批次号")
    @TableField("batch_no")
    private String batchNo;

    /**
     * 结算单含税金额
     */
    @ApiModelProperty(value = "结算单含税金额")
    @TableField("stmt_amt")
    private BigDecimal stmtAmt;

    /**
     * 结算单核对总金额
     */
    @ApiModelProperty(value = "结算单核对总金额")
    @TableField("stmt_total_amt")
    private BigDecimal stmtTotalAmt;

    /**
     * 单据类型（收退类型）
     */
    @ApiModelProperty(value = "单据类型（收退类型）")
    @TableField("voucher_type")
    private String voucherType;

    /**
     * 单据类型描述
     */
    @ApiModelProperty(value = "单据类型描述")
    @TableField("voucher_type_txt")
    private String voucherTypeTxt;

    /**
     * 门店
     */
    @ApiModelProperty(value = "门店")
    @TableField("store")
    private String store;

    /**
     * 送达方
     */
    @ApiModelProperty(value = "送达方")
    @TableField("send_to")
    private String sendTo;

    /**
     * 送达方名称
     */
    @ApiModelProperty(value = "送达方名称")
    @TableField("send_to_txt")
    private String sendToTxt;

    /**
     * 收退货日期
     */
    @ApiModelProperty(value = "收退货日期")
    @TableField("rr_date")
    private Date rrDate;

    /**
     * 采购订单号
     */
    @ApiModelProperty(value = "采购订单号")
    @TableField("po_no")
    private String poNo;

    /**
     * 收货号
     */
    @ApiModelProperty(value = "收货号")
    @TableField("mr_no")
    private String mrNo;

    /**
     * 商品编码
     */
    @ApiModelProperty(value = "商品编码")
    @TableField("goods")
    private String goods;

    /**
     * 商品名称
     */
    @ApiModelProperty(value = "商品名称")
    @TableField("goods_txt")
    private String goodsTxt;

    /**
     * 物料号
     */
    @ApiModelProperty(value = "物料号")
    @TableField("mrtl")
    private String mrtl;

    /**
     * 物料描述
     */
    @ApiModelProperty(value = "物料描述")
    @TableField("mrtl_txt")
    private String mrtlTxt;

    /**
     * 数量（卖场）
     */
    @ApiModelProperty(value = "数量（卖场）")
    @TableField("amount")
    private BigDecimal amount;

    /**
     * 数量（计算箱数）
     */
    @ApiModelProperty(value = "数量（计算箱数）")
    @TableField("amt_inbox")
    private BigDecimal amtInbox;

    /**
     * 单价（卖场）
     */
    @ApiModelProperty(value = "单价（卖场）")
    @TableField("price")
    private BigDecimal price;

    /**
     * 计算箱价
     */
    @ApiModelProperty(value = "计算箱价")
    @TableField("price_inbox")
    private BigDecimal priceInbox;

    /**
     * 税率
     */
    @ApiModelProperty(value = "税率")
    @TableField("tax")
    private String tax;

    /**
     * 折前金额（未税）
     */
    @ApiModelProperty(value = "折前金额（未税）")
    @TableField("price_bef_disc_extax")
    private BigDecimal priceBefDiscExtax;

    /**
     * 折后金额（未税）
     */
    @ApiModelProperty(value = "折后金额（未税）")
    @TableField("price_aft_disc_extax")
    private BigDecimal priceAftDiscExtax;

    /**
     * 折前金额（含税）
     */
    @ApiModelProperty(value = "折前金额（含税）")
    @TableField("price_bef_disc")
    private BigDecimal priceBefDisc;

    /**
     * 折后金额（含税）
     */
    @ApiModelProperty(value = "折后金额（含税）")
    @TableField("price_aft_disc")
    private BigDecimal priceAftDisc;

    /**
     * 扣点比率
     */
    @ApiModelProperty(value = "扣点比率")
    @TableField("deduct_point")
    private String deductPoint;

    /**
     * sap扣点比例
     */
    @ApiModelProperty(value = "sap扣点比例")
    @TableField("sap_deduct_point")
    private BigDecimal sapDeductPoint;

    /**
     * 费用名称
     */
    @ApiModelProperty(value = "费用名称")
    @TableField("expense_name")
    private String expenseName;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    @TableField("comments")
    private String comments;

    /**
     * sap客户编号
     */
    @ApiModelProperty(value = "sap客户编号")
    @TableField("sap_cust")
    private String sapCust;

    /**
     * sap销售订单
     */
    @ApiModelProperty(value = "sap销售订单")
    @TableField("sales_order")
    private String salesOrder;

    /**
     * sap提单
     */
    @ApiModelProperty(value = "sap提单")
    @TableField("bol_no")
    private String bolNo;

    /**
     * 差异金额
     */
    @ApiModelProperty(value = "差异金额")
    @TableField("diff_money")
    private BigDecimal diffMoney;

    /**
     * 差异单价
     */
    @ApiModelProperty(value = "差异单价")
    @TableField("diff_price")
    private BigDecimal diffPrice;

    /**
     * 差异数量
     */
    @ApiModelProperty(value = "差异数量")
    @TableField("diff_amt")
    private BigDecimal diffAmt;

    /**
     * 差异承担方
     */
    @ApiModelProperty(value = "差异承担方")
    @TableField("bearer")
    private String bearer;

    /**
     * 虚拟单号
     */
    @ApiModelProperty(value = "虚拟单号")
    @TableField("virtual_no")
    private String virtualNo;

    /**
     * 抓取账号
     */
    @ApiModelProperty(value = "抓取账号")
    @TableField("fetch_no")
    private String fetchNo;

    /**
     * 匹配单号
     */
    @ApiModelProperty(value = "匹配单号")
    @TableField("match_no")
    private String matchNo;

    /**
     * 数据来源
     */
    @ApiModelProperty(value = "数据来源")
    @TableField("source_type")
    private String sourceType;

    /**
     * 销售组织代码
     */
    @ApiModelProperty(value = "销售组织代码")
    @TableField("sales_org")
    private String salesOrg;

    /**
     * 对账状态描述
     */
    @ApiModelProperty(value = "对账状态描述")
    @TableField("acct_status_txt")
    private String acctStatusTxt;

    /**
     * 费用单号
     */
    @ApiModelProperty(value = "费用单号")
    @TableField("expense_no")
    private String expenseNo;

    /**
     * 是否标记删除:1-是;0-否
     */
    @ApiModelProperty(value = "是否标记删除:1-是;0-否")
    @TableField("is_delete")
    private Integer isDelete;

    /**
     * 原进价金额
     */
    @ApiModelProperty(value = "原进价金额")
    @TableField("orig_price")
    private BigDecimal origPrice;

    /**
     * 促销进价金额
     */
    @ApiModelProperty(value = "促销进价金额")
    @TableField("prom_price")
    private BigDecimal promPrice;

    /**
     * 售达方代码
     */
    @ApiModelProperty(value = "售达方代码")
    @TableField("sale_to")
    private String saleTo;

    /**
     * 售达方名称
     */
    @ApiModelProperty(value = "售达方名称")
    @TableField("sale_to_txt")
    private String saleToTxt;

    /**
     * 商联流水号
     */
    @ApiModelProperty(value = "商联流水号")
    @TableField("sl_no")
    private String slNo;

    /**
     * 标记删除原因
     */
    @ApiModelProperty(value = "标记删除原因")
    @TableField("delete_reason")
    private String deleteReason;

    /**
     * 标记删除时间
     */
    @ApiModelProperty(value = "标记删除时间")
    @TableField("delete_time")
    private String deleteTime;

    /**
     * 商联卖场网站删除标记
     */
    @ApiModelProperty(value = "商联卖场网站删除标记")
    @TableField("sl_dele")
    private String slDele;

    /**
     * 删除人
     */
    @ApiModelProperty(value = "删除人")
    @TableField("delete_by")
    private String deleteBy;

    /**
     * 手工备注
     */
    @ApiModelProperty(value = "手工备注")
    @TableField("sgbz")
    private String sgbz;

    /**
     * 商联数据类型：收退货结算单/折让费用
     */
    @ApiModelProperty(value = "商联数据类型：收退货结算单/折让费用")
    @TableField("sl_data_type")
    private String slDataType;

    /**
     * 原价
     */
    @ApiModelProperty(value = "原价")
    @TableField("base_price")
    private BigDecimal basePrice;

    /**
     * 系统标识/来源
     */
    @ApiModelProperty(value = "系统标识/来源")
    @TableField("source_sys_id")
    private String sourceSysId;

    /**
     * 收货数量
     */
    @ApiModelProperty(value = "收货数量")
    @TableField("shsl")
    private BigDecimal shsl;

    /**
     * 匹配原因
     */
    @ApiModelProperty(value = "匹配原因")
    @TableField("mtch_reason")
    private String mtchReason;

    /**
     * 匹配原因描述
     */
    @ApiModelProperty(value = "匹配原因描述")
    @TableField("mtch_reason_txt")
    private String mtchReasonTxt;

    /**
     * 单号匹配原因
     */
    @ApiModelProperty(value = "单号匹配原因")
    @TableField("order_mtch_reason")
    private String orderMtchReason;

    /**
     * 单号匹配原因描述
     */
    @ApiModelProperty(value = "单号匹配原因描述")
    @TableField("order_mtch_reason_txt")
    private String orderMtchReasonTxt;

    /**
     * 条码号
     */
    @ApiModelProperty(value = "条码号")
    @TableField("bar_code")
    private String barCode;

    /**
     * 明细汇总金额
     */
    @ApiModelProperty(value = "明细汇总金额")
    @TableField("sum_amount")
    private BigDecimal sumAmount;

    /**
     * 汇总行项目uuid
     */
    @ApiModelProperty(value = "汇总行项目uuid")
    @TableField("merge_uuid")
    private String mergeUuid;

    /**
     * 是否是合并数据:1-是;0-否
     */
    @ApiModelProperty(value = "是否是合并数据:1-是;0-否")
    @TableField("is_merge")
    private Integer isMerge;

    /**
     * 上传人id;
     */
    @ApiModelProperty(value = "上传人id;")
    @TableField("upload_by")
    private String uploadBy;

    /**
     * 上传人姓名;
     */
    @ApiModelProperty(value = "上传人姓名;")
    @TableField("upload_by_txt")
    private String uploadByTxt;

    /**
     * 上传时间;
     */
    @ApiModelProperty(value = "上传时间;")
    @TableField("upload_time")
    private Date uploadTime;

    /**
     * 业态编码
     */
    @ApiModelProperty(value = "业态编码")
    @TableField("operation_type")
    private String operationType;

    /**
     * 业态描述
     */
    @ApiModelProperty(value = "业态描述")
    @TableField("operation_type_txt")
    private String operationTypeTxt;

    /**
     * 匹配key
     */
    @ApiModelProperty(value = "匹配key")
    @TableField("mtch_key")
    private String mtchKey;

    /**
     * 强匹备注
     */
    @ApiModelProperty(value = "强匹备注")
    @TableField("mtch_reason_remark")
    private String mtchReasonRemark;

    /**
     * 匹配方式
     */
    @ApiModelProperty(value = "匹配方式")
    @TableField("mtch_mode")
    private Integer mtchMode;

    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人")
    @TableField("create_by")
    private String createBy;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    @TableField("create_time")
    private Date createTime;

    /**
     * 更新人
     */
    @ApiModelProperty(value = "更新人")
    @TableField("update_by")
    private String updateBy;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    @TableField("update_time")
    private Date updateTime;

    /**
     * 最小包装单位数量
     */
    @ApiModelProperty(value = "最小包装单位数量")
    @TableField("min_unit_num")
    private BigDecimal minUnitNum;

    /**
     * 分组编码
     */
    @ApiModelProperty(value = "分组编码")
    @TableField("group_no")
    private Integer groupNo;

    /**
     * 分组编码
     */
    @ApiModelProperty(value = "分组编码(F开头)")
    @TableField(exist = false)
    private String group;

    /**
     * 最小单位差异数量
     */
    @ApiModelProperty(value = "最小单位差异数量")
    @TableField("diff_min_amt")
    private BigDecimal diffMinAmt;

    /**
     * 最小包装单位
     */
    @ApiModelProperty(value = "最小包装单位")
    @TableField("min_unit")
    private String minUnit;

    /**
     * 费用产线
     */
    @ApiModelProperty(value = "费用产线")
    @TableField("product_line")
    private String productLine;

    /**
     * 结算单位
     */
    @ApiModelProperty(value = "结算单位")
    @TableField("settlement_unit")
    private String settlementUnit;

    /**
     * 对账单位
     */
    @ApiModelProperty(value = "对账单位")
    @TableField("acct_unit")
    private String acctUnit;

    /**
     * 对账数量
     */
    @ApiModelProperty(value = "对账数量")
    @TableField("acct_num")
    private BigDecimal acctNum;

    /**
     * 系统代码
     */
    @ApiModelProperty(value = "系统代码")
    @TableField("sys_code")
    private String sysCode;

    /**
     * 系统描述
     */
    @ApiModelProperty(value = "系统描述")
    @TableField("sys_txt")
    private String sysTxt;

    /**
     * 事业部代码
     */
    @ApiModelProperty(value = "事业部代码")
    @TableField("bu")
    private String bu;

    /**
     * 事业部描述
     */
    @ApiModelProperty(value = "事业部描述")
    @TableField("bu_txt")
    private String buTxt;

    /**
     * 集团
     */
    @ApiModelProperty(value = "集团")
    @TableField("grp_desc")
    private String grpDesc;

    /**
     * 外包装单位
     */
    @ApiModelProperty(value = "外包装单位")
    @TableField("pack_unit")
    private String packUnit;

    /**
     * 是否定量包装
     */
    @ApiModelProperty(value = "是否定量包装")
    @TableField("fixed_quan_pack")
    private String fixedQuanPack;

    /**
     * 合同费用开始日期
     */
    @ApiModelProperty(value = "合同费用开始日期")
    @TableField("contract_start_date")
    private Date contractStartDate;

    /**
     * 合同费用结束日期
     */
    @ApiModelProperty(value = "合同费用结束日期")
    @TableField("contract_end_date")
    private Date contractEndDate;

    @ApiModelProperty(value = "对账批次卖场数据id")
    @TableField("mkt_id")
    private Long mktId;

    @ApiModelProperty(value = "对账批次号生成日期")
    private Date batchDate;

}
