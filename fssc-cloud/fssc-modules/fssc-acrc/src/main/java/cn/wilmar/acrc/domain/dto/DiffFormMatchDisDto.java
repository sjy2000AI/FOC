package cn.wilmar.acrc.domain.dto;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @Description: 无法匹配流程行项目显示类
 * @Author: xinpu
 * @Date: 2024-01-18 16:37
 * @Version: v1.0
 **/
@ApiModel(value = "DiffFormMatchDisDto", description = "无法匹配流程行项目显示类")
@ExcelIgnoreUnannotated
@Data
public class DiffFormMatchDisDto extends BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @ApiModelProperty(value = "我司对账数量")
    @ExcelProperty("我司对账数量")
    BigDecimal acctNum;
    @ApiModelProperty(value = "是否存在物料转换系数")
    @ExcelProperty("物料是否可用")
    String mrtlAvailableTxt;
    @ApiModelProperty(value = "对账数量差异颜色标识")
    private boolean quantityDiffColor;

    @ApiModelProperty(value = "结算数量差异颜色标识")
    private boolean sumAmtInboxDiffColor;

    @ApiModelProperty(value = "业务单号")
    private String businessId;
    @ApiModelProperty(value = "行项目编码-一个单据的唯一key")
    private String itemId;
    @ApiModelProperty(value = "对账批次号")
    private String batchNo;
    @ApiModelProperty(value = "序号-流水号")
    @ExcelProperty("序号")
    private String itemNumIndex;
    @ApiModelProperty(value = "分组号", notes = "命名规则：F+7分组编码，不够补0")
    @ExcelProperty("分组号")
    private String group;
    @ApiModelProperty(value = "分组编码", notes = "整数")
    private Integer groupNo;
    @ApiModelProperty(value = "是否在途盘盈亏", notes = "0-正常数据，1-触发盘盈亏（草稿或流程中）")
    private int profitStatus;
    @ApiModelProperty(value = "合并标识，根据对账规则动态生成，例如对账规则采购订单号+物料时：分组号#采购订单号#物料号")
    private String customQuantityId;
    @ApiModelProperty(value = "客户采购订单号")
    @ExcelProperty("客户采购订单号")
    private String poNo;
    @ApiModelProperty(value = "客户新采购订单号")
    @ExcelProperty("客户新采购订单号")
    private String newPoNo;
    @ApiModelProperty(value = "客户验收单号", notes = "收货号")
    @ExcelProperty("验收单号")
    private String mrNo;
    @ApiModelProperty(value = "销售订单")
    @ExcelProperty("销售订单")
    private String salesOrder;
    @ApiModelProperty(value = "送达方")
    @ExcelProperty("送达方代码")
    private String sendTo;
    @ApiModelProperty(value = "送达方名称")
    @ExcelProperty("送达方名称")
    private String sendToTxt;
    @ApiModelProperty(value = "条码号")
    @ExcelProperty("条码号")
    private String barCode;
    @ApiModelProperty(value = "商品编码")
    @ExcelProperty("商品编码")
    private String goods;
    @ApiModelProperty(value = "商品名称")
    private String goodsTxt;
    @ApiModelProperty(value = "收退货日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date rrDate;
    @ApiModelProperty(value = "物料描述")
    @ExcelProperty("物料描述")
    private String mrtlTxt;
    @ApiModelProperty(value = "物料")
    @ExcelProperty("物料号")
    private String mrtl;
    @ApiModelProperty(value = "客户对账数量")
    @ExcelProperty("客户对账数量")
    private BigDecimal docAmt;
    @ApiModelProperty(value = "对账单位")
    @ExcelProperty("对账单位")
    private String acctUnit;
    @ApiModelProperty(value = "差异数量")
    @ExcelProperty("差异数量")
    private BigDecimal diffAmt;
    @ApiModelProperty(value = "理货状态")
    @ExcelProperty("数据状态")
    private String tallyStatusDesc;
    @ApiModelProperty(value = "备注")
    @ExcelProperty("备注")
    private String comments;

    @ApiModelProperty(value = "理货工厂")
    @ExcelProperty("理货工厂")
    private String tallyPlant;

    @ApiModelProperty(value = "理货工厂描述")
    @ExcelProperty("理货工厂描述")
    private String tallyPlantTxt;

    @ApiModelProperty(value = "客户结算数量")
    @ExcelProperty("客户结算数量")
    private BigDecimal sumAmtInbox;

    @ApiModelProperty(value = "销售数量")
    @ExcelProperty("销售数量")
    private BigDecimal salesAmt;

    @ApiModelProperty(value = "销售单位")
    @ExcelProperty("销售单位")
    private String salesUnit;

    @ApiModelProperty(value = "pgi日期")
    @ExcelProperty("PGI日期")
    @DateTimeFormat("yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date pgiDate;

    @ApiModelProperty(value = "提单号")
    @ExcelProperty("提单号")
    private String bolNo;

    @ApiModelProperty(value = "提单行项目")
    @ExcelProperty("提单行项目")
    private String bolItemNo;

    @ApiModelProperty(value = "系统发票")
    @ExcelProperty("系统发票")
    private String sysInvoice;

    @ApiModelProperty(value = "系统发票日期")
    @ExcelProperty("系统发票日期")
    @DateTimeFormat("yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date invoiceDate;

    @ApiModelProperty(value = "规格")
    @ExcelProperty("规格")
    private String spec;

    @ApiModelProperty(value = "厂商编码")
    @ExcelProperty("厂商编码")
    private String cscode;

    @ApiModelProperty(value = "厂商编码描述")
    @ExcelProperty("厂商编码描述")
    private String cstext;

    @ApiModelProperty(value = "单据编号/结算单号")
    @ExcelProperty("结算单号")
    private String docNo;

    @ApiModelProperty(value = "理货状态编码")
    private String tallyStatus;

    @ApiModelProperty(value = "匹配原因")
    private String mtchReason;

    @ApiModelProperty(value = "匹配原因描述")
    private String mtchReasonTxt;

    @ApiModelProperty(value = "重量单位")
    private String unit;

    @ApiModelProperty(value = "折扣率", notes = "sap扣点比例")
    private BigDecimal deductPoint;

    @ApiModelProperty(value = "折扣金额")
    private BigDecimal discountAmount;

    @ApiModelProperty(value = "含税单价")
    private BigDecimal unitPrice;

    @ApiModelProperty(value = "税率")
    private BigDecimal tax;

    @ApiModelProperty(value = "折后含税金额")
    private BigDecimal priceAftDisc;

    @ApiModelProperty(value = "折后未税金额")
    private BigDecimal priceAftDiscExtax;

    @ApiModelProperty(value = "折前含税金额")
    private BigDecimal priceBefDisc;

    @ApiModelProperty(value = "折前未税金额")
    private BigDecimal priceBefDiscExtax;

    @ApiModelProperty(value = "匹配方式，0-自动匹配（系统匹配）1-手工匹配")
    private Integer mtchMode;

    @ApiModelProperty(value = " 数据来源 M-已匹配；U-未匹配；C-已取消；D-已删除")
    private String sourceType;

    @ApiModelProperty(value = "是否可选择：2为不可选")
    private Integer selectStatus;

    @ApiModelProperty(value = "数据状态-已取消页面用")
    private String dataStatusTxt;

    // 以下我司单边数据用，不能删除
    /**
     * 生产线
     */
    private String prodLine;

    /**
     * 客户代码（售达方）
     */
    private String saleTo;

    /**
     * 客户名称
     */
    private String saleToTxt;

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
     * 最小单位差异数量
     */
    private BigDecimal diffMinAmt;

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
     * 销售组织代码
     */
    private String salesOrg;

    /**
     * 对账状态描述
     */
    private String acctStatusTxt;

    /**
     * 发票行项目
     */
    private String invoiceItem;

    /**
     * 事业部编码
     */
    private String bu;

    /**
     * 事业部名称
     */
    private String buTxt;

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
     * 销售组织名称
     */
    private String salesOrgTxt;

    /**
     * 商联流水号
     */
    private String slNo;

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
     * 开票类型
     */
    private String invoiceType;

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
    private String refId;

    /**
     * 是否拆分:1-是;0-否
     */
    private Integer isSplit;

    /**
     * 拆分次数
     */
    private Integer splitCount;

    /**
     * 序号
     */
    private String seqId;


    /**
     * 虚拟销售组织
     */
    private String virtualVkorg;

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
     * ZDF数量
     */
    private BigDecimal zdfNum;

    /**
     * 订单单价
     */
    private BigDecimal soPrice;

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
     * 客户单价
     */
    private BigDecimal customerPrice;

    /**
     * 已开票数量
     */
    private BigDecimal invoicedNum;

    /**
     * 装运类型
     */
    private String shipType;

    /**
     * 装运条件
     */
    private String shipCond;

    /**
     * 国际贸易条款
     */
    private String incoterms1;

    /**
     * 价格组(客户)
     */
    private String priceGrp;

    /**
     * 工厂
     */
    private String plant;

    /**
     * 匹配状态(M:已匹配;U:未匹配;C:已取消;D:已删除)
     */
    private String sourceTypeTxt;

    /**
     * ZDF提单
     */
    private String zdfBolNo;

    /**
     * ZDF提单行项目
     */
    private String zdfBolItemNo;

    /**
     * 提单类型
     */
    private String lfart;

    /**
     * 折扣金额
     */
    private BigDecimal kbetr;

    /**
     * 订单类型
     */
    private String orderType;

    /**
     * 数据类型标识 TZ-调整单 TH-退货
     */
    private String dataTypeFlag;

    /**
     * 理货岗
     */
    private String tallyEmpname;

    /**
     * 是否卖场物料清单内我司单边，0=是，1=否
     */
    private int isMarketMrtl;

    /**
     * zdf日期
     */
    private Date zdfDate;

    /**
     * 吨数
     */
    private BigDecimal tonAmt;

    /**
     * 参照的系统发票
     */
    private String refSysInvoice;

    /**
     * 参照的系统发票行项目
     */
    private String refInvoiceItem;
    /**
     * 临时匹配key，无法匹配流程合并时使用
     */
    private String tempMtckKey;

    /**
     * 虚拟物料编码
     */
    private String tempMrtl;

    /**
     * 数据源编码
     */
    private String dataSource;

    /**
     * 数据源描述
     */
    private String dataSourceTxt;

    /**
     * 差异编码
     */
    private String diffCode;

    /**
     * 差异描述
     */
    @ExcelProperty("差异描述")
    private String diffTxt;

    /**
     * 对账数量
     */
    private BigDecimal recosQty;

    /**
     * 业务唯一码
     */
    private String uniqueCode;

    /**
     * 结算单位
     */
    private String settlementUnit;

    /**
     * 是否定量包装
     */
    @ApiModelProperty(value = "是否定量包装")
    private String fixedQuanPack;

    @ApiModelProperty(value = "id")
    private Long id;

    @ApiModelProperty(value = "ZW送货地址")
    @ExcelProperty("ZW送货地址")
    private String shippingAddr;

    @ApiModelProperty(value = "合并标识(Y:有合并；N:未合并)")
    private String mergeFlag;

    @ApiModelProperty(value = "匹配百分比")
    private BigDecimal matchPercentage;

    @ApiModelProperty(value = "在凭证中的条件单位")
    private String kmein;

    @ApiModelProperty(value = "不存在物料单位映射关系")
    private Integer noTransRelation;

    @ApiModelProperty(value = "送达方采购订单号")
    private  String recipientPo;
    
    @ApiModelProperty("卖场slNo清单：更新卖场客户结算单位用")
    private List<String> slNoList;

    @ApiModelProperty(value = "批次拆分项目的上层项目")
    private String uecha;

    @ApiModelProperty(value = "批号")
    private String charg;

    @ApiModelProperty(value = "对账金额")
    private BigDecimal acctAmt;

    @ApiModelProperty(value = "外包装单位")
    private String packUnit;

    @ApiModelProperty(value = "外包装单位数量")
    private BigDecimal packUnitNum;

    @ApiModelProperty(value = "外包装单位数量")
    private BigDecimal packUnitPrice;

    @ApiModelProperty(value = "提单抬头备注")
    private String delvoRemark;

    @ApiModelProperty(value = "开票批次号")
    private String manualInvoiceNo;

    @ApiModelProperty(value = "已匹配数量标记，0-未匹配有量差，1-已匹配无量差")
    private int matchedQuantityFlag;

    @ApiModelProperty(value = "单边数据匹配标记，0-否，1-是")
    private int matchedSingleSideFlag;

}


