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
 * 人工开票_我司数据
 */
@Data
@ApiModel(description = "人工开票_我司数据")
@TableName("acrc_manual_invoice_sap_data")
public class AcrcManualInvoiceSapData implements Serializable {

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
     * 系统发票
     */
    @ApiModelProperty(value = "系统发票")
    @TableField("sys_invoice")
    private String sysInvoice;

    /**
     * 提单
     */
    @ApiModelProperty(value = "提单")
    @TableField("bol_no")
    private String bolNo;

    /**
     * 销售订单
     */
    @ApiModelProperty(value = "销售订单")
    @TableField("sales_order")
    private String salesOrder;

    /**
     * 生产线
     */
    @ApiModelProperty(value = "生产线")
    @TableField("prod_line")
    private String prodLine;

    /**
     * 开票日期
     */
    @ApiModelProperty(value = "开票日期")
    @TableField("invoice_date")
    private Date invoiceDate;

    /**
     * pgi日期
     */
    @ApiModelProperty(value = "pgi日期")
    @TableField("pgi_date")
    private Date pgiDate;

    /**
     * 客户代码（售达方）
     */
    @ApiModelProperty(value = "客户代码（售达方）")
    @TableField("sale_to")
    private String saleTo;

    /**
     * 客户名称
     */
    @ApiModelProperty(value = "客户名称")
    @TableField("sale_to_txt")
    private String saleToTxt;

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
     * 客户采购订单号
     */
    @ApiModelProperty(value = "客户采购订单号")
    @TableField("po_no")
    private String poNo;

    /**
     * 客户收货号
     */
    @ApiModelProperty(value = "客户收货号")
    @TableField("mr_no")
    private String mrNo;

    /**
     * 客户新采购订单号
     */
    @ApiModelProperty(value = "客户新采购订单号")
    @TableField("new_po_no")
    private String newPoNo;

    /**
     * 物料
     */
    @ApiModelProperty(value = "物料")
    @TableField("mrtl")
    private String mrtl;

    /**
     * 物料描述
     */
    @ApiModelProperty(value = "物料描述")
    @TableField("mrtl_txt")
    private String mrtlTxt;

    /**
     * 规格
     */
    @ApiModelProperty(value = "规格")
    @TableField("spec")
    private String spec;

    /**
     * 销售数量
     */
    @ApiModelProperty(value = "销售数量")
    @TableField("sales_amt")
    private BigDecimal salesAmt;

    /**
     * 销售单位
     */
    @ApiModelProperty(value = "销售单位")
    @TableField("sales_unit")
    private String salesUnit;

    /**
     * 含税单价
     */
    @ApiModelProperty(value = "含税单价")
    @TableField("unit_price")
    private BigDecimal unitPrice;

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
     * 税率
     */
    @ApiModelProperty(value = "税率")
    @TableField("tax")
    private BigDecimal tax;

    /**
     * zdf反馈金额
     */
    @ApiModelProperty(value = "zdf反馈金额")
    @TableField("zdf_price")
    private BigDecimal zdfPrice;

    /**
     * 会计凭证
     */
    @ApiModelProperty(value = "会计凭证")
    @TableField("voucher")
    private String voucher;

    /**
     * sap扣点比例
     */
    @ApiModelProperty(value = "sap扣点比例")
    @TableField("sap_deduct_point")
    private BigDecimal sapDeductPoint;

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
     * sap销售订单抬头文本
     */
    @ApiModelProperty(value = "sap销售订单抬头文本")
    @TableField("head_txt")
    private String headTxt;

    /**
     * 物料中类
     */
    @ApiModelProperty(value = "物料中类")
    @TableField("mrtl_class")
    private String mrtlClass;

    /**
     * 匹配单号
     */
    @ApiModelProperty(value = "匹配单号")
    @TableField("match_no")
    private String matchNo;

    /**
     * zdf日期
     */
    @ApiModelProperty(value = "zdf日期")
    @TableField("zdf_date")
    private Date zdfDate;

    /**
     * 数据来源 M-已匹配；U-未匹配
     */
    @ApiModelProperty(value = "数据来源 M-已匹配；U-未匹配")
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
     * 发票行项目
     */
    @ApiModelProperty(value = "发票行项目")
    @TableField("invoice_item")
    private String invoiceItem;

    /**
     * 事业部编码
     */
    @ApiModelProperty(value = "事业部编码")
    @TableField("bu")
    private String bu;

    /**
     * 事业部名称
     */
    @ApiModelProperty(value = "事业部名称")
    @TableField("bu_txt")
    private String buTxt;

    /**
     * 已清账标记
     */
    @ApiModelProperty(value = "已清账标记")
    @TableField("is_clear")
    private String isClear;

    /**
     * 币种
     */
    @ApiModelProperty(value = "币种")
    @TableField("crcy")
    private String crcy;

    /**
     * 币种描述
     */
    @ApiModelProperty(value = "币种描述")
    @TableField("crcy_txt")
    private String crcyTxt;

    /**
     * 生产线描述
     */
    @ApiModelProperty(value = "生产线描述")
    @TableField("prod_line_txt")
    private String prodLineTxt;

    /**
     * 是否标记删除:1-是;0-否
     */
    @ApiModelProperty(value = "是否标记删除:1-是;0-否")
    @TableField("is_delete")
    private Integer isDelete;

    /**
     * 分销渠道
     */
    @ApiModelProperty(value = "分销渠道")
    @TableField("sale_channel")
    private String saleChannel;

    /**
     * 分销渠道名称
     */
    @ApiModelProperty(value = "分销渠道名称")
    @TableField("sale_channel_txt")
    private String saleChannelTxt;

    /**
     * 信贷控制范围
     */
    @ApiModelProperty(value = "信贷控制范围")
    @TableField("credit_area")
    private String creditArea;

    /**
     * 信贷控制范围名称
     */
    @ApiModelProperty(value = "信贷控制范围名称")
    @TableField("credit_area_txt")
    private String creditAreaTxt;

    /**
     * 销售组织名称
     */
    @ApiModelProperty(value = "销售组织名称")
    @TableField("sales_org_txt")
    private String salesOrgTxt;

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
     * 吨数
     */
    @ApiModelProperty(value = "吨数")
    @TableField("ton_amt")
    private BigDecimal tonAmt;

    /**
     * 重量单位
     */
    @ApiModelProperty(value = "重量单位")
    @TableField("unit")
    private String unit;

    /**
     * 开票类型
     */
    @ApiModelProperty(value = "开票类型")
    @TableField("invoice_type")
    private String invoiceType;

    /**
     * 商品编码
     */
    @ApiModelProperty(value = "商品编码")
    @TableField("goods")
    private String goods;

    /**
     * 厂商编码
     */
    @ApiModelProperty(value = "厂商编码")
    @TableField("cscode")
    private String cscode;

    /**
     * 厂商编码描述
     */
    @ApiModelProperty(value = "厂商编码描述")
    @TableField("cstext")
    private String cstext;

    /**
     * 是否贸易订单
     */
    @ApiModelProperty(value = "是否贸易订单")
    @TableField("mydd")
    private String mydd;

    /**
     * 物料中类代码
     */
    @ApiModelProperty(value = "物料中类代码")
    @TableField("mrtl_class_code")
    private String mrtlClassCode;

    /**
     * 物料产线
     */
    @ApiModelProperty(value = "物料产线")
    @TableField("mrtl_line")
    private String mrtlLine;

    /**
     * 物料产线描述
     */
    @ApiModelProperty(value = "物料产线描述")
    @TableField("mrtl_line_txt")
    private String mrtlLineTxt;

    /**
     * 系统标识/来源
     */
    @ApiModelProperty(value = "系统标识/来源")
    @TableField("zzsys")
    private String zzsys;

    /**
     * 价格
     */
    @ApiModelProperty(value = "价格")
    @TableField("zpryx")
    private BigDecimal zpryx;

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
     * 参照行项目id
     */
    @ApiModelProperty(value = "参照行项目id")
    @TableField("ref_id")
    private String refId;

    /**
     * 是否拆分:1-是;0-否
     */
    @ApiModelProperty(value = "是否拆分:1-是;0-否")
    @TableField("is_split")
    private Integer isSplit;

    /**
     * 拆分次数
     */
    @ApiModelProperty(value = "拆分次数")
    @TableField("split_count")
    private Integer splitCount;

    /**
     * 序号
     */
    @ApiModelProperty(value = "序号")
    @TableField("seq_id")
    private String seqId;

    /**
     * 条码号
     */
    @ApiModelProperty(value = "条码号")
    @TableField("bar_code")
    private String barCode;

    /**
     * 虚拟销售组织
     */
    @ApiModelProperty(value = "虚拟销售组织")
    @TableField("virtual_vkorg")
    private String virtualVkorg;

    /**
     * 折扣金额
     */
    @ApiModelProperty(value = "折扣金额")
    @TableField("discount_amount")
    private BigDecimal discountAmount;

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
     * 订单渠道代码
     */
    @ApiModelProperty(value = "订单渠道代码")
    @TableField("order_channel")
    private String orderChannel;

    /**
     * 订单渠道描述
     */
    @ApiModelProperty(value = "订单渠道描述")
    @TableField("order_channel_txt")
    private String orderChannelTxt;

    /**
     * pgi状态
     */
    @ApiModelProperty(value = "pgi状态")
    @TableField("pgi_state")
    private String pgiState;

    /**
     * 开票状态
     */
    @ApiModelProperty(value = "开票状态")
    @TableField("invoice_state")
    private String invoiceState;

    /**
     * 提单创建日期
     */
    @ApiModelProperty(value = "提单创建日期")
    @TableField("bl_create_date")
    private Date blCreateDate;

    /**
     * 匹配方式
     */
    @ApiModelProperty(value = "匹配方式")
    @TableField("mtch_mode")
    private Integer mtchMode;

    /**
     * 提单行项目
     */
    @ApiModelProperty(value = "提单行项目")
    @TableField("bol_item_no")
    private String bolItemNo;

    /**
     * 销售订单行项目
     */
    @ApiModelProperty(value = "销售订单行项目")
    @TableField("sales_order_item")
    private String salesOrderItem;

    /**
     * 装运点
     */
    @ApiModelProperty(value = "装运点")
    @TableField("shipping_point")
    private String shippingPoint;

    /**
     * 装运点描述
     */
    @ApiModelProperty(value = "装运点描述")
    @TableField("shipping_point_txt")
    private String shippingPointTxt;

    /**
     * 理货工厂
     */
    @ApiModelProperty(value = "理货工厂")
    @TableField("tally_plant")
    private String tallyPlant;

    /**
     * 理货工厂描述
     */
    @ApiModelProperty(value = "理货工厂描述")
    @TableField("tally_plant_txt")
    private String tallyPlantTxt;

    /**
     * zdf数量
     */
    @ApiModelProperty(value = "zdf数量")
    @TableField("zdf_num")
    private BigDecimal zdfNum;

    /**
     * 订单单价
     */
    @ApiModelProperty(value = "订单单价")
    @TableField("so_price")
    private BigDecimal soPrice;

    /**
     * 已开票数量
     */
    @ApiModelProperty(value = "已开票数量")
    @TableField("invoiced_num")
    private BigDecimal invoicedNum;

    /**
     * 箱数
     */
    @ApiModelProperty(value = "箱数")
    @TableField("box_num")
    private BigDecimal boxNum;

    /**
     * 吨数
     */
    @ApiModelProperty(value = "吨数")
    @TableField("ton_num")
    private BigDecimal tonNum;

    /**
     * 最小包装单位数量
     */
    @ApiModelProperty(value = "最小包装单位数量")
    @TableField("min_unit_num")
    private BigDecimal minUnitNum;

    /**
     * 提单单位数量
     */
    @ApiModelProperty(value = "提单单位数量")
    @TableField("bol_unit_num")
    private BigDecimal bolUnitNum;

    /**
     * 单价(按箱)
     */
    @ApiModelProperty(value = "单价(按箱)")
    @TableField("box_price")
    private BigDecimal boxPrice;

    /**
     * 单价(按吨)
     */
    @ApiModelProperty(value = "单价(按吨)")
    @TableField("ton_price")
    private BigDecimal tonPrice;

    /**
     * 单价(按最小包装单位)
     */
    @ApiModelProperty(value = "单价(按最小包装单位)")
    @TableField("min_unit_price")
    private BigDecimal minUnitPrice;

    /**
     * 单价(按提单单位)
     */
    @ApiModelProperty(value = "单价(按提单单位)")
    @TableField("bol_unit_price")
    private BigDecimal bolUnitPrice;

    /**
     * 装运类型
     */
    @ApiModelProperty(value = "装运类型")
    @TableField("ship_type")
    private String shipType;

    /**
     * 装运条件
     */
    @ApiModelProperty(value = "装运条件")
    @TableField("ship_cond")
    private String shipCond;

    /**
     * 国际贸易条款 (部分1)
     */
    @ApiModelProperty(value = "国际贸易条款 (部分1)")
    @TableField("incoterms1")
    private String incoterms1;

    /**
     * 价格组(客户)
     */
    @ApiModelProperty(value = "价格组(客户)")
    @TableField("price_grp")
    private String priceGrp;

    /**
     * 工厂(自有或外部)
     */
    @ApiModelProperty(value = "工厂(自有或外部)")
    @TableField("plant")
    private String plant;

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
     * 对账单位
     */
    @ApiModelProperty(value = "对账单位")
    @TableField("acct_unit")
    private String acctUnit;

    /**
     * 最小单位差异数量
     */
    @ApiModelProperty(value = "最小单位差异数量")
    @TableField("diff_min_amt")
    private BigDecimal diffMinAmt;

    /**
     * zdf提单
     */
    @ApiModelProperty(value = "zdf提单")
    @TableField("zdf_bol_no")
    private String zdfBolNo;

    /**
     * ZDF提单行项目
     */
    @ApiModelProperty(value = "ZDF提单行项目")
    @TableField("zdf_bol_item_no")
    private String zdfBolItemNo;

    /**
     * 提单类型
     */
    @ApiModelProperty(value = "提单类型")
    @TableField("lfart")
    private String lfart;

    /**
     *
     */
    @ApiModelProperty(value = "")
    @TableField("kbetr")
    private BigDecimal kbetr;

    /**
     * 订单类型
     */
    @ApiModelProperty(value = "订单类型")
    @TableField("order_type")
    private String orderType;

    /**
     * 数据类型标识：TZ-调整单 TH-退货
     */
    @ApiModelProperty(value = "数据类型标识：TZ-调整单 TH-退货")
    @TableField("data_type_flag")
    private String dataTypeFlag;

    /**
     * 对账金额
     */
    @ApiModelProperty(value = "对账金额")
    @TableField("acct_amt")
    private BigDecimal acctAmt;

    /**
     * 单价(外包装单位)
     */
    @ApiModelProperty(value = "单价(外包装单位)")
    @TableField("pack_unit_price")
    private BigDecimal packUnitPrice;

    /**
     * 外包装单位
     */
    @ApiModelProperty(value = "外包装单位")
    @TableField("pack_unit")
    private String packUnit;

    /**
     * 外包装单位数量
     */
    @ApiModelProperty(value = "外包装单位数量")
    @TableField("pack_unit_num")
    private BigDecimal packUnitNum;

    /**
     * 对账数量
     */
    @ApiModelProperty(value = "对账数量")
    @TableField("acct_num")
    private BigDecimal acctNum;

    /**
     * 是否定量包装
     */
    @ApiModelProperty(value = "是否定量包装")
    @TableField("fixed_quan_pack")
    private String fixedQuanPack;

    /**
     * 提单抬头备注
     */
    @ApiModelProperty(value = "提单抬头备注")
    @TableField("delvo_remark")
    private String delvoRemark;

    /**
     * 送货地址
     */
    @ApiModelProperty(value = "送货地址")
    @TableField("shipping_addr")
    private String shippingAddr;

    /**
     * 在凭证中的条件单位
     */
    @ApiModelProperty(value = "在凭证中的条件单位")
    @TableField("kmein")
    private String kmein;

    /**
     * 不存在物料单位映射关系 0-false, 1-true
     */
    @ApiModelProperty(value = "不存在物料单位映射关系 0-false, 1-true")
    @TableField("no_trans_relation")
    private Integer noTransRelation;

    /**
     * 运达方的采购订单编号
     */
    @ApiModelProperty(value = "运达方的采购订单编号")
    @TableField("recipient_po")
    private String recipientPo;

    @ApiModelProperty(value = "对账批次我司数据id")
    @TableField("sap_id")
    private Long sapId;

    @ApiModelProperty(value = "对账批次号生成日期")
    private Date batchDate;

}
