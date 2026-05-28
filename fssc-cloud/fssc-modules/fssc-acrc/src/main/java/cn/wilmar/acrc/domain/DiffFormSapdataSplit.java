package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 未匹配数据跟进流程-sap对账数据拆分表
 * @author xinpu
 * @TableName diff_form_sapdata_split
 */
@TableName(value ="diff_form_sapdata_split")
@Data
public class DiffFormSapdataSplit implements Serializable {
    /**
     * 序号
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 销售组织代码
     */
    private String salesOrg;

    /**
     * 销售组织名称
     */
    private String salesOrgTxt;

    /**
     * 事业部编码
     */
    private String bu;

    /**
     * 事业部名称
     */
    private String buTxt;

    /**
     * 客户代码（售达方）
     */
    private String saleTo;

    /**
     * 客户名称
     */
    private String saleToTxt;

    /**
     * 对账状态
     */
    private String acctStatus;

    /**
     * 对账批次号
     */
    private String batchNo;

    /**
     * 系统发票
     */
    private String sysInvoice;

    /**
     * 提单
     */
    private String bolNo;

    /**
     * 销售订单
     */
    private String salesOrder;

    /**
     * 生产线
     */
    private String prodLine;

    /**
     * 开票日期
     */
    private Date invoiceDate;

    /**
     * pgi日期
     */
    private Date pgiDate;

    /**
     * 送达方
     */
    private String sendTo;

    /**
     * 送达方名称
     */
    private String sendToTxt;

    /**
     * 客户采购订单号
     */
    private String poNo;

    /**
     * 客户收货号
     */
    private String mrNo;

    /**
     * 客户新采购订单号
     */
    private String newPoNo;

    /**
     * 物料
     */
    private String mrtl;

    /**
     * 物料描述
     */
    private String mrtlTxt;

    /**
     * 规格
     */
    private String spec;

    /**
     * 销售数量
     */
    private BigDecimal salesAmt;

    /**
     * 销售单位
     */
    private String salesUnit;

    /**
     * 含税单价
     */
    private BigDecimal unitPrice;

    /**
     * 折前金额（未税）
     */
    private BigDecimal priceBefDiscExtax;

    /**
     * 折后金额（未税）
     */
    private BigDecimal priceAftDiscExtax;

    /**
     * 折前金额（含税）
     */
    private BigDecimal priceBefDisc;

    /**
     * 折后金额（含税）
     */
    private BigDecimal priceAftDisc;

    /**
     * 拆分折前金额（未税）
     */
    private BigDecimal splitPriceBefDiscExtax;

    /**
     * 拆分折后金额（未税）
     */
    private BigDecimal splitPriceAftDiscExtax;

    /**
     * 拆分折前金额（含税）
     */
    private BigDecimal splitPriceBefDisc;

    /**
     * 拆分折后金额（含税）
     */
    private BigDecimal splitPriceAftDisc;

    /**
     * 可用折前金额（未税）
     */
    @TableField(exist = false)
    private BigDecimal availablePriceBefDiscExtax;

    /**
     * 可用折后金额（未税）
     */
    @TableField(exist = false)
    private BigDecimal availablePriceAftDiscExtax;

    /**
     * 可用折前金额（含税）
     */
    @TableField(exist = false)
    private BigDecimal availablePriceBefDisc;

    /**
     * 可用折后金额（含税）
     */
    @TableField(exist = false)
    private BigDecimal availablePriceAftDisc;

    /**
     * 税率
     */
    private BigDecimal tax;

    /**
     * zdf反馈金额
     */
    private BigDecimal zdfPrice;

    /**
     * 会计凭证
     */
    private String voucher;

    /**
     * sap扣点比例
     */
    private BigDecimal sapDeductPoint;

    /**
     * 差异金额
     */
    private BigDecimal diffMoney;

    /**
     * 差异单价
     */
    private BigDecimal diffPrice;

    /**
     * 差异数量
     */
    private BigDecimal diffAmt;

    /**
     * 差异承担方
     */
    private String bearer;

    /**
     * 虚拟单号
     */
    private String virtualNo;

    /**
     * sap销售订单抬头文本
     */
    private String headTxt;

    /**
     * 物料中类
     */
    private String mrtlClass;

    /**
     * 匹配单号
     */
    private String matchNo;

    /**
     * zdf日期
     */
    private Date zdfDate;

    /**
     * 数据来源 M-已匹配；U-未匹配
     */
    private String sourceType;

    /**
     * 对账状态描述
     */
    private String acctStatusTxt;

    /**
     * 发票行项目
     */
    private String invoiceItem;

    /**
     * 已清账标记
     */
    private String isClear;

    /**
     * 币种
     */
    private String crcy;

    /**
     * 币种描述
     */
    private String crcyTxt;

    /**
     * 生产线描述
     */
    private String prodLineTxt;

    /**
     * 是否标记删除:1-是;0-否
     */
    private Integer isDelete;

    /**
     * 分销渠道
     */
    private String saleChannel;

    /**
     * 分销渠道名称
     */
    private String saleChannelTxt;

    /**
     * 信贷控制范围
     */
    private String creditArea;

    /**
     * 信贷控制范围名称
     */
    private String creditAreaTxt;

    /**
     * 标记删除原因
     */
    private String deleteReason;

    /**
     * 标记删除时间
     */
    private String deleteTime;

    /**
     * 删除人
     */
    private String deleteBy;

    /**
     * 手工备注
     */
    private String sgbz;

    /**
     * 吨数
     */
    private BigDecimal tonAmt;

    /**
     * 重量单位
     */
    private String unit;

    /**
     * 开票类型
     */
    private String invoiceType;

    /**
     * 商品编码
     */
    private String goods;

    /**
     * 厂商编码
     */
    private String cscode;

    /**
     * 厂商编码描述
     */
    private String cstext;

    /**
     * 是否贸易订单
     */
    private String mydd;

    /**
     * 物料中类代码
     */
    private String mrtlClassCode;

    /**
     * 物料产线
     */
    private String mrtlLine;

    /**
     * 物料产线描述
     */
    private String mrtlLineTxt;

    /**
     * 系统标识/来源
     */
    private String zzsys;

    /**
     * 价格
     */
    private BigDecimal zpryx;

    /**
     * 匹配原因
     */
    private String mtchReason;

    /**
     * 匹配原因描述
     */
    private String mtchReasonTxt;

    /**
     * 单号匹配原因
     */
    private String orderMtchReason;

    /**
     * 单号匹配原因描述
     */
    private String orderMtchReasonTxt;

    /**
     * 参照行项目id
     */
    private Long refId;

    /**
     * 是否拆分:1-是;0-否
     */
    private Integer isSplit;

    /**
     * 拆分次数
     */
    private Integer splitCount;

    /**
     * 条码号
     */
    private String barCode;

    /**
     * 虚拟销售组织
     */
    private String virtualVkorg;

    /**
     * 折扣金额
     */
    private BigDecimal discountAmount;

    /**
     * 匹配key
     */
    private String mtchKey;

    /**
     * 强匹备注
     */
    private String mtchReasonRemark;

    /**
     * 订单渠道代码
     */
    private String orderChannel;

    /**
     * 订单渠道描述
     */
    private String orderChannelTxt;

    /**
     * pgi状态
     */
    private String pgiState;

    /**
     * 开票状态
     */
    private String invoiceState;

    /**
     * 提单创建日期
     */
    private Date blCreateDate;

    /**
     * 匹配方式
     */
    private Integer mtchMode;

    /**
     * 提单行项目
     */
    private String bolItemNo;

    /**
     * 销售订单行项目
     */
    private String salesOrderItem;

    /**
     * 装运点
     */
    private String shippingPoint;

    /**
     * 装运点描述
     */
    private String shippingPointTxt;

    /**
     * 理货工厂
     */
    private String tallyPlant;

    /**
     * 理货工厂描述
     */
    private String tallyPlantTxt;

    /**
     * zdf数量
     */
    private BigDecimal zdfNum;

    /**
     * 订单单价
     */
    private BigDecimal soPrice;

    /**
     * 已开票数量
     */
    private BigDecimal invoicedNum;

    /**
     * 箱数
     */
    private BigDecimal boxNum;

    /**
     * 吨数
     */
    private BigDecimal tonNum;

    /**
     * 最小包装单位数量
     */
    private BigDecimal minUnitNum;

    /**
     * 提单单位数量
     */
    private BigDecimal bolUnitNum;

    /**
     * 拆分销售数量
     */
    private BigDecimal splitSalesAmt;

    /**
     * 拆分箱数
     */
    private BigDecimal splitBoxNum;

    /**
     * 拆分吨数
     */
    private BigDecimal splitTonNum;

    /**
     * 拆分最小包装单位数量
     */
    private BigDecimal splitMinUnitNum;

    /**
     * 拆分提单单位数量
     */
    private BigDecimal splitBolUnitNum;

    /**
     * 可用销售数量
     */
    @TableField(exist = false)
    private BigDecimal availableSalesAmt;

    /**
     * 可用箱数
     */
    @TableField(exist = false)
    private BigDecimal availableBoxNum;

    /**
     * 可用吨数
     */
    @TableField(exist = false)
    private BigDecimal availableTonNum;

    /**
     * 可用最小包装单位数量
     */
    @TableField(exist = false)
    private BigDecimal availableMinUnitNum;

    /**
     * 可用提单单位数量
     */
    @TableField(exist = false)
    private BigDecimal availableBolUnitNum;

    /**
     * 单价(按箱)
     */
    private BigDecimal boxPrice;

    /**
     * 单价(按吨)
     */
    private BigDecimal tonPrice;

    /**
     * 单价(按最小包装单位)
     */
    private BigDecimal minUnitPrice;

    /**
     * 单价(按提单单位)
     */
    private BigDecimal bolUnitPrice;

    /**
     * 装运类型
     */
    private String shipType;

    /**
     * 装运条件
     */
    private String shipCond;

    /**
     * 国际贸易条款 (部分1)
     */
    private String incoterms1;

    /**
     * 价格组(客户)
     */
    private String priceGrp;

    /**
     * 工厂(自有或外部)
     */
    private String plant;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 分组编码
     */
    private Integer groupNo;

    /**
     * 对账单位
     */
    private String acctUnit;

    /**
     * 最小单位差异数量
     */
    private BigDecimal diffMinAmt;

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

    @ApiModelProperty(value = "拆分外包装单位数量")
    private BigDecimal splitPackUnitNum;

    @ApiModelProperty(value = "对账数量")
    private BigDecimal acctNum;

    @ApiModelProperty(value = "是否定量包装")
    private String fixedQuanPack;

    @ApiModelProperty(value = "提单抬头备注")
    private String delvoRemark;

    @ApiModelProperty(value = "送货地址")
    private String shippingAddr;

    @ApiModelProperty(value = "在凭证中的条件单位")
    private String kmein;

    /**
     * 拆分折扣金额
     */
    @ApiModelProperty(value = "拆分折扣金额")
    private BigDecimal splitDiscountAmount;

    @ApiModelProperty(value = "可用折扣金额")
    @TableField(exist = false)
    private BigDecimal availableDiscountAmount;

    @ApiModelProperty(value = "送达方采购订单号")
    private  String recipientPo;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}