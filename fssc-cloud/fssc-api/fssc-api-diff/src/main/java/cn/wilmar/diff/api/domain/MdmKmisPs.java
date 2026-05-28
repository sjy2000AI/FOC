package cn.wilmar.diff.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: kmis直连价策单主数据
 * @Author: xinpu
 * @Date: 2024-01-24 9:24
 * @Version: v1.0
 **/
@ApiModel(value = "MdmKmisPs", description = "kmis直连价策单主数据")
@TableName(value = "mdm_kmis_ps")
@Data
public class MdmKmisPs extends BaseEntity implements Serializable {
    /** 序号 */
    @ApiModelProperty(value = "序号")
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 批次号 */
    @ApiModelProperty(value = "批次号")
    private String batchId;
    /** 行项目编号 */
    @ApiModelProperty(value = "行项目编号")
    private Integer rowNum;
    /** 传输时间戳 */
    @ApiModelProperty(value = "传输时间戳")
    private Date sTimeStamp;
    /** 申请人 */
    @ApiModelProperty(value = "申请人")
    private String applicant;
    /** 申请单号-价策单号 */
    @ApiModelProperty(value = "申请单号-价策单号")
    private String appNo;
    /** 销售组织 */
    @ApiModelProperty(value = "销售组织")
    private String vkorg;
    /** 零售商系统代码：所属系统 */
    @ApiModelProperty(value = "零售商系统代码：所属系统")
    private String kdgrp;
    /** 所属系统名称 */
    @ApiModelProperty(value = "所属系统名称")
    private String ktext;
    /** 客户代码 */
    @ApiModelProperty(value = "客户代码")
    private String cust;
    /** 客户代码名称 */
    @ApiModelProperty(value = "客户代码名称")
    private String custTxt;
    /** 送达方代码 */
    @ApiModelProperty(value = "送达方代码")
    private String sendTo;
    /** 送达方名称 */
    @ApiModelProperty(value = "送达方名称")
    private String sendToTxt;
    /** 开始时间：开始日期 */
    @ApiModelProperty(value = "开始时间：开始日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date startDate;
    /** 结束时间：结束日期 */
    @ApiModelProperty(value = "结束时间：结束日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date endDate;
    /** 产品sap代码：物料编码 */
    @ApiModelProperty(value = "产品sap代码：物料编码")
    private String matnr;
    /** 产品名称：此字段进存储kmis数据用;不在任何业务中使用 */
    @ApiModelProperty(value = "产品名称：此字段仅存储kmis数据用，不在任何业务中使用")
    private String maktx;
    /** 限量：申请数量（箱） */
    @ApiModelProperty(value = "限量：申请数量（箱）")
    private BigDecimal psLimit;
    /** 基准ka价（箱） */
    @ApiModelProperty(value = "基准ka价（箱）")
    private BigDecimal kaBasicBox;
    /** 基准ka价（瓶） */
    @ApiModelProperty(value = "基准ka价（瓶）")
    private BigDecimal kaBasicBottle;
    /** 特供ka价（箱） */
    @ApiModelProperty(value = "特供ka价（箱）")
    private BigDecimal kaSpecialBox;
    /** 特供ka价（瓶） */
    @ApiModelProperty(value = "特供ka价（瓶）")
    private BigDecimal kaSpecialBottle;
    /** 分公司承担（y601)：活动力度（箱） */
    @ApiModelProperty(value = "分公司承担（y601)：活动力度（箱）")
    private BigDecimal y601;
    /** 工厂承担（kd18） */
    @ApiModelProperty(value = "工厂承担（kd18）")
    private BigDecimal kd18;
    /** 溢价承担 */
    @ApiModelProperty(value = "溢价承担")
    private BigDecimal premium;
    /** 产品线编码 */
    @ApiModelProperty(value = "产品线编码")
    private String prdlineId;
    /** 产品线名称 */
    @ApiModelProperty(value = "产品线名称")
    private String prdlineTxt;
    /** 费用投入中类编码 */
    @ApiModelProperty(value = "费用投入中类编码")
    private String middleClassId;
    /** 费用投入中类名称 */
    @ApiModelProperty(value = "费用投入中类名称")
    private String middleClassTxt;
    /** 费用投入小类编码 */
    @ApiModelProperty(value = "费用投入小类编码")
    private String littleClassId;
    /** 费用投入小类名称 */
    @ApiModelProperty(value = "费用投入小类名称")
    private String littleClassTxt;
    /** 最小可卖单位系数 */
    @ApiModelProperty(value = "最小可卖单位系数")
    private BigDecimal miniSellUnit;
    /** 特价金额：特供价总额 */
    @ApiModelProperty(value = "特价金额：特供价总额")
    private BigDecimal bargainAmount;
    /** 项目组（根据映射表自动带出） */
    @ApiModelProperty(value = "项目组（根据映射表自动带出）")
    private String proGroup;
    /** 是否确认：x或空;x表示已写入ccp的价策单数据表 */
    @ApiModelProperty(value = "是否确认：x或空", notes = "x表示已写入ccp的价策单数据表")
    private String bSubmit;
    /** 价策申请时间 */
    @ApiModelProperty(value = "价策申请时间")
    private Date applicationDate;
    /** 业态编码 */
    @ApiModelProperty(value = "业态编码")
    private String operationType;
    /** 特价指引加价力度 */
    @ApiModelProperty(value = "特价指引加价力度")
    private BigDecimal pmStrength;
    /** 是否限量 */
    @ApiModelProperty(value = "是否限量")
    private String isLimitQuantity;
    /** 日志序号 */
    @ApiModelProperty(value = "日志序号")
    private Long logId;

    // 非数据库字段
    @ApiModelProperty(value= "价策单金额")
    @Excel(name = "特价金额")
    @TableField(exist = false)
    private BigDecimal amountSum;

    @ApiModelProperty(value= "价策单已使用总金额")
    @Excel(name = "已使用金额")
    @TableField(exist = false)
    private BigDecimal sumUsedAmount;

    @ApiModelProperty(value= "可用金额")
    @Excel(name = "可用金额")
    @TableField(exist = false)
    private BigDecimal availableAmount;
    
    @ApiModelProperty(value = "可用数量")
    @Excel(name = "可用数量")
    @TableField(exist = false)
    private BigDecimal availableNum;
    
    @ApiModelProperty(value = "已使用数量")
    @Excel(name = "已使用数量")
    @TableField(exist = false)
    private BigDecimal sumUsedNum;
}