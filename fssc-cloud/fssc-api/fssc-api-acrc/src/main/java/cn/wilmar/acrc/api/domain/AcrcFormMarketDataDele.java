package cn.wilmar.acrc.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 对账平台-客户数据
 * @TableName acrc_form_market_data_dele
 */
@TableName(value ="acrc_form_market_data_dele")
@Data
public class AcrcFormMarketDataDele implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 单据编号/结算单号
     */
    private String docNo;

    /**
     * 对账状态
     */
    private String acctStatus;

    /**
     * 对账批次号
     */
    private String batchNo;

    /**
     * 结算单含税金额
     */
    private BigDecimal stmtAmt;

    /**
     * 结算单核对总金额
     */
    private BigDecimal stmtTotalAmt;

    /**
     * 单据类型（收退类型）
     */
    private String voucherType;

    /**
     * 单据类型描述
     */
    private String voucherTypeTxt;

    /**
     * 门店
     */
    private String store;

    /**
     * 送达方
     */
    private String sendTo;

    /**
     * 送达方名称
     */
    private String sendToTxt;

    /**
     * 收退货日期
     */
    private Date rrDate;

    /**
     * 采购订单号
     */
    private String poNo;

    /**
     * 收货号
     */
    private String mrNo;

    /**
     * 商品编码
     */
    private String goods;

    /**
     * 商品名称
     */
    private String goodsTxt;

    /**
     * 物料号
     */
    private String mrtl;

    /**
     * 物料描述
     */
    private String mrtlTxt;

    /**
     * 数量（卖场）
     */
    private BigDecimal amount;

    /**
     * 数量（计算箱数）
     */
    private BigDecimal amtInbox;

    /**
     * 单价（卖场）
     */
    private BigDecimal price;

    /**
     * 计算箱价
     */
    private BigDecimal priceInbox;

    /**
     * 税率
     */
    private String tax;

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
     * 扣点比率
     */
    private String deductPoint;

    /**
     * sap扣点比例
     */
    private BigDecimal sapDeductPoint;

    /**
     * 费用名称
     */
    private String expenseName;

    /**
     * 备注
     */
    private String comments;

    /**
     * sap客户编号
     */
    private String sapCust;

    /**
     * sap销售订单
     */
    private String salesOrder;

    /**
     * sap提单
     */
    private String bolNo;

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
     * 抓取账号
     */
    private String fetchNo;

    /**
     * 匹配单号
     */
    private String matchNo;

    /**
     * 数据来源
     */
    private String sourceType;

    /**
     * 销售组织代码
     */
    private String salesOrg;

    /**
     * 对账状态描述
     */
    private String acctStatusTxt;

    /**
     * 费用单号
     */
    private String expenseNo;

    /**
     * 是否标记删除:1-是;0-否
     */
    private Integer isDelete;

    /**
     * 原进价金额
     */
    private BigDecimal origPrice;

    /**
     * 促销进价金额
     */
    private BigDecimal promPrice;

    /**
     * 售达方代码
     */
    private String saleTo;

    /**
     * 售达方名称
     */
    private String saleToTxt;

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
     * 商联卖场网站删除标记
     */
    private String slDele;

    /**
     * 删除人
     */
    private String deleteBy;

    /**
     * 手工备注
     */
    private String sgbz;

    /**
     * 商联数据类型：收退货结算单/折让费用
     */
    private String slDataType;

    /**
     * 原价
     */
    private BigDecimal basePrice;

    /**
     * 系统标识/来源
     */
    private String sourceSysId;

    /**
     * 收货数量
     */
    private BigDecimal shsl;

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
     * 条码号
     */
    private String barCode;

    /**
     * 明细汇总金额
     */
    private BigDecimal sumAmount;

    /**
     * 汇总行项目uuid
     */
    private String mergeUuid;

    /**
     * 是否是合并数据:1-是;0-否
     */
    private Integer isMerge;

    /**
     * 上传人id;
     */
    private String uploadBy;

    /**
     * 上传人姓名;
     */
    private String uploadByTxt;

    /**
     * 上传时间;
     */
    private Date uploadTime;

    /**
     * 业态编码
     */
    private String operationType;

    /**
     * 业态描述
     */
    private String operationTypeTxt;

    /**
     * 匹配key
     */
    private String mtchKey;

    /**
     * 强匹备注
     */
    private String mtchReasonRemark;

    /**
     * 匹配方式
     */
    private Integer mtchMode;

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
     * 最小包装单位数量
     */
    private BigDecimal minUnitNum;

    /**
     * 分组编码
     */
    private Integer groupNo;

    /**
     * 最小单位差异数量
     */
    private BigDecimal diffMinAmt;

    /**
     * 最小包装单位
     */
    private String minUnit;


    @ApiModelProperty(value = "页面加载时间")
    private Date pageLoadingTime;

    @ApiModelProperty(value = "是否来自标记删除表", notes = "对账明细数据表区分未对账客户数据来源")
    @TableField(exist = false)
    private int fromDele;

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
     * 销售组织描述
     */
    @ApiModelProperty(value = "销售组织描述")
    @TableField(exist = false)
    private String salesOrgTxt;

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

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}