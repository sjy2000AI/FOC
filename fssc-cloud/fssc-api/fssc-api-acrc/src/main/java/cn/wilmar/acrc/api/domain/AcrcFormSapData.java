package cn.wilmar.acrc.api.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 对账平台_我司数据
 *
 * @TableName acrc_form_sap_data
 */
@TableName(value = "acrc_form_sap_data")
@Data
public class AcrcFormSapData extends BaseEntity implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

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
     * 系统发票
     */
    @ApiModelProperty(value = "系统发票")
    private String sysInvoice;

    /**
     * 提单
     */
    @ApiModelProperty(value = "提单")
    private String bolNo;

    /**
     * 销售订单
     */
    @ApiModelProperty(value = "销售订单")
    private String salesOrder;

    /**
     * 生产线
     */
    @ApiModelProperty(value = "生产线")
    private String prodLine;

    /**
     * 开票日期
     */
    @ApiModelProperty(value = "开票日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date invoiceDate;

    /**
     * pgi日期
     */
    @ApiModelProperty(value = "pgi日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date pgiDate;

    /**
     * 客户代码（售达方）
     */
    @ApiModelProperty(value = "客户代码（售达方）")
    private String saleTo;

    /**
     * 客户名称
     */
    @ApiModelProperty(value = "客户名称")
    private String saleToTxt;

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
     * 客户采购订单号
     */
    @ApiModelProperty(value = "客户采购订单号")
    private String poNo;

    /**
     * 客户收货号
     */
    @ApiModelProperty(value = "客户收货号")
    private String mrNo;

    /**
     * 客户新采购订单号
     */
    @ApiModelProperty(value = "客户新采购订单号")
    private String newPoNo;

    /**
     * 物料
     */
    @ApiModelProperty(value = "物料")
    private String mrtl;

    /**
     * 物料描述
     */
    @ApiModelProperty(value = "物料描述")
    private String mrtlTxt;

    /**
     * 规格
     */
    @ApiModelProperty(value = "规格")
    private String spec;

    /**
     * 销售数量
     */
    @ApiModelProperty(value = "销售数量")
    private BigDecimal salesAmt;

    /**
     * 销售单位
     */
    @ApiModelProperty(value = "销售单位(提单单位)")
    private String salesUnit;

    /**
     * 含税单价
     */
    @ApiModelProperty(value = "含税单价(提单单价)")
    private BigDecimal unitPrice;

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
     * 税率
     */
    @ApiModelProperty(value = "税率")
    private BigDecimal tax;

    /**
     * zdf反馈金额
     */
    @ApiModelProperty(value = "zdf反馈金额")
    private BigDecimal zdfPrice;

    /**
     * 会计凭证
     */
    @ApiModelProperty(value = "会计凭证")
    private String voucher;

    /**
     * sap扣点比例
     */
    @ApiModelProperty(value = "sap扣点比例")
    private BigDecimal sapDeductPoint;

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
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String bearer;

    /**
     * 虚拟单号
     */
    @ApiModelProperty(value = "虚拟单号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String virtualNo;

    /**
     * sap销售订单抬头文本
     */
    @ApiModelProperty(value = "销售订单抬头文本")
    private String headTxt;

    /**
     * 物料中类
     */
    @ApiModelProperty(value = "物料中类")
    private String mrtlClass;

    /**
     * 匹配单号
     */
    @ApiModelProperty(value = "匹配单号")
    private String matchNo;

    /**
     * zdf日期
     */
    @ApiModelProperty(value = "zdf日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date zdfDate;

    /**
     * 数据来源
     */
    @ApiModelProperty(value = "匹配状态(M/U/C/D)")
    private String sourceType;

    /**
     * 数据来源描述
     */
    @ApiModelProperty(value = "匹配状态(M:已匹配;U:未匹配;C:已取消;D:已删除)")
    @TableField(exist = false)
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
     * 发票行项目
     */
    @ApiModelProperty(value = "发票行项目")
    private String invoiceItem;

    /**
     * 事业部编码
     */
    @ApiModelProperty(value = "事业部编码")
    private String bu;

    /**
     * 事业部名称
     */
    @ApiModelProperty(value = "事业部名称")
    private String buTxt;

    /**
     * 已清账标记
     */
    @ApiModelProperty(value = "已清账标记")
    private String isClear;

    /**
     * 币种
     */
    @ApiModelProperty(value = "币种")
    private String crcy;

    /**
     * 币种描述
     */
    @ApiModelProperty(value = "币种描述")
    private String crcyTxt;

    /**
     * 生产线描述
     */
    @ApiModelProperty(value = "生产线描述")
    private String prodLineTxt;

    /**
     * 是否标记删除:1-是;0-否
     */
    @ApiModelProperty(value = "是否标记删除:1-是;0-否")
    private Integer isDelete;

    /**
     * 分销渠道
     */
    @ApiModelProperty(value = "分销渠道")
    private String saleChannel;

    /**
     * 分销渠道名称
     */
    @ApiModelProperty(value = "分销渠道名称")
    private String saleChannelTxt;

    /**
     * 信贷控制范围
     */
    @ApiModelProperty(value = "信贷控制范围")
    private String creditArea;

    /**
     * 信贷控制范围名称
     */
    @ApiModelProperty(value = "信贷控制范围名称")
    private String creditAreaTxt;

    /**
     * 销售组织名称
     */
    @ApiModelProperty(value = "销售组织名称")
    private String salesOrgTxt;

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
     * 删除人
     */
    @ApiModelProperty(value = "删除人")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String deleteBy;

    /**
     * 手工备注
     */
    @ApiModelProperty(value = "手工备注")
    private String sgbz;

    /**
     * 吨数
     */
    @ApiModelProperty(value = "吨数")
    private BigDecimal tonAmt;

    /**
     * 重量单位
     */
    @ApiModelProperty(value = "重量单位")
    private String unit;

    /**
     * 开票类型
     */
    @ApiModelProperty(value = "开票类型")
    private String invoiceType;

    /**
     * 商品编码
     */
    @ApiModelProperty(value = "商品编码")
    private String goods;

    /**
     * 厂商编码
     */
    @ApiModelProperty(value = "厂商编码")
    private String cscode;

    /**
     * 厂商编码描述
     */
    @ApiModelProperty(value = "厂商编码描述")
    private String cstext;

    /**
     * 是否贸易订单
     */
    @ApiModelProperty(value = "是否贸易订单")
    private String mydd;

    /**
     * 物料中类代码
     */
    @ApiModelProperty(value = "物料中类代码")
    private String mrtlClassCode;

    /**
     * 物料产线
     */
    @ApiModelProperty(value = "物料产线")
    private String mrtlLine;

    /**
     * 物料产线描述
     */
    @ApiModelProperty(value = "物料产线描述")
    private String mrtlLineTxt;

    /**
     * 系统标识/来源
     */
    @ApiModelProperty(value = "系统标识/来源")
    private String zzsys;

    /**
     * 价格
     */
    @ApiModelProperty(value = "价格")
    private BigDecimal zpryx;

    /**
     * 匹配原因
     */
    @ApiModelProperty(value = "匹配原因")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String mtchReason;

    /**
     * 匹配原因描述
     */
    @ApiModelProperty(value = "匹配原因描述")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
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
     * 参照行项目id
     */
    @ApiModelProperty(value = "参照行项目id")
    private String refId;

    /**
     * 是否拆分:1-是;0-否
     */
    @ApiModelProperty(value = "是否拆分:1-是;0-否")
    private Integer isSplit;

    /**
     * 拆分次数
     */
    @ApiModelProperty(value = "拆分次数")
    private Integer splitCount;

    /**
     * 序号
     */
    @ApiModelProperty(value = "序号")
    private String seqId;

    /**
     * 条码号
     */
    @ApiModelProperty(value = "条码号")
    private String barCode;

    /**
     * 虚拟销售组织
     */
    @ApiModelProperty(value = "虚拟销售组织")
    private String virtualVkorg;

    /**
     * 折扣金额
     */
    @ApiModelProperty(value = "折扣金额(扣点金额)")
    private BigDecimal discountAmount;

    /**
     * 匹配key
     */
    @ApiModelProperty(value = "匹配key")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String mtchKey;

    /**
     * 强匹备注
     */
    @ApiModelProperty(value = "强匹备注")
    private String mtchReasonRemark;

    /**
     * 订单渠道代码
     */
    @ApiModelProperty(value = "订单渠道代码")
    private String orderChannel;

    /**
     * 订单渠道描述
     */
    @ApiModelProperty(value = "订单渠道描述")
    private String orderChannelTxt;

    /**
     * pgi状态
     */
    @ApiModelProperty(value = "pgi状态")
    private String pgiState;

    /**
     * 开票状态
     */
    @ApiModelProperty(value = "开票状态")
    private String invoiceState;

    /**
     * 提单创建日期
     */
    @ApiModelProperty(value = "提单创建日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date blCreateDate;

    /**
     * 匹配方式
     */
    @ApiModelProperty(value = "匹配方式")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer mtchMode;

    /**
     * 提单行项目
     */
    @ApiModelProperty(value = "提单行项目")
    private String bolItemNo;

    /**
     * 销售订单行项目
     */
    @ApiModelProperty(value = "销售订单行项目")
    private String salesOrderItem;

    /**
     * 装运点
     */
    @ApiModelProperty(value = "装运点")
    private String shippingPoint;

    /**
     * 装运点描述
     */
    @ApiModelProperty(value = "装运点描述")
    private String shippingPointTxt;

    /**
     * 理货工厂
     */
    @ApiModelProperty(value = "理货工厂")
    private String tallyPlant;

    /**
     * 理货工厂描述
     */
    @ApiModelProperty(value = "理货工厂描述")
    private String tallyPlantTxt;

    /**
     * ZDF数量
     */
    @ApiModelProperty(value = "ZDF数量")
    private BigDecimal zdfNum;

    /**
     * 订单单价
     */
    @ApiModelProperty(value = "订单单价")
    private BigDecimal soPrice;

    /**
     * 箱数
     */
    @ApiModelProperty(value = "箱数")
    private BigDecimal boxNum;

    /**
     * 吨数
     */
    @ApiModelProperty(value = "吨数")
    private BigDecimal tonNum;

    /**
     * 最小包装单位数量
     */
    @ApiModelProperty(value = "最小包装单位数量")
    private BigDecimal minUnitNum;

    /**
     * 提单单位数量
     */
    @ApiModelProperty(value = "提单单位数量")
    private BigDecimal bolUnitNum;

    /**
     * 单价(按箱)
     */
    @ApiModelProperty(value = "单价(按箱)")
    private BigDecimal boxPrice;

    /**
     * 单价(按吨)
     */
    @ApiModelProperty(value = "单价(按吨)")
    private BigDecimal tonPrice;

    /**
     * 单价(按最小包装单位)
     */
    @ApiModelProperty(value = "单价(按最小包装单位)")
    private BigDecimal minUnitPrice;

    /**
     * 单价(按提单单位)
     */
    @ApiModelProperty(value = "单价(按提单单位)")
    private BigDecimal bolUnitPrice;

    /**
     * 已开票数量
     */
    @ApiModelProperty(value = "已开票数量")
    private BigDecimal invoicedNum;

    /**
     * 装运类型
     */
    @ApiModelProperty(value = "装运类型")
    private String shipType;

    /**
     * 装运条件
     */
    @ApiModelProperty(value = "装运条件")
    private String shipCond;

    /**
     * 国际贸易条款
     */
    @ApiModelProperty(value = "国际贸易条款")
    private String incoterms1;

    /**
     * 价格组(客户)
     */
    @ApiModelProperty(value = "价格组(客户)")
    private String priceGrp;

    /**
     * 工厂
     */
    @ApiModelProperty(value = "工厂")
    private String plant;

    /*
     * 分组编码
     */
    @ApiModelProperty(value = "分组编码")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer groupNo;

    @ApiModelProperty(value = "分组号(F开头的)")
    @TableField(exist = false)
    private String group;
    /**
     * 对账单位
     */
    @ApiModelProperty(value = "对账单位")
    private String acctUnit;

    @ApiModelProperty(value = "ZDF提单")
    private String zdfBolNo;

    @ApiModelProperty(value = "ZDF提单行项目")
    private String zdfBolItemNo;

    @ApiModelProperty(value = "提单类型")
    private String lfart;

    @ApiModelProperty(value = "kbetr")
    private BigDecimal kbetr;

    @ApiModelProperty(value = "订单类型")
    private String orderType;

    @ApiModelProperty(value = "不存在物料单位映射关系")
    Integer noTransRelation = 0;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * 临时匹配key，无法匹配流程合并时使用
     */
    @ApiModelProperty(value = "临时匹配key，无法匹配流程合并时使用")
    @TableField(exist = false)
    private String tempMtckKey;

    @ApiModelProperty(value = "批次拆分项目的上层项目")
    @TableField(exist = false)
    private String uecha;

    @ApiModelProperty(value = "批号")
    @TableField(exist = false)
    private String charg;

    /**
     * 临时匹配key，无法匹配流程合并时使用
     */
    @ApiModelProperty(value = "虚拟物料单号：物料映射的组编码")
    @TableField(exist = false)
    private String tempMrtl;

    @ApiModelProperty(value = "对账数量")
    private BigDecimal acctNum;

    @ApiModelProperty(value = "参照的系统发票")
    @TableField(exist = false)
    private String refSysInvoice;

    @ApiModelProperty(value = "参照的系统发票行项目")
    @TableField(exist = false)
    private String refInvoiceItem;

    @ApiModelProperty(value = "数据类型标识 TZ-调整单 TH-退货")
    private String dataTypeFlag;

    @ApiModelProperty(value = "对账金额")
    private BigDecimal acctAmt;

    @ApiModelProperty(value = "外包装单位")
    private String packUnit;

    @ApiModelProperty(value = "外包装单位数量")
    private BigDecimal packUnitNum;

    @ApiModelProperty(value = "外包装单位数量")
    private BigDecimal packUnitPrice;

    @ApiModelProperty(value = "是否定量包装")
    private String fixedQuanPack;

    @ApiModelProperty(value = "提单抬头备注")
    private String delvoRemark;

    @ApiModelProperty(value = "送货地址")
    private String shippingAddr;

    @ApiModelProperty(value = "在凭证中的条件单位")
    private String kmein;

    @ApiModelProperty(value = "送达方采购订单号")
    private  String recipientPo;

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
