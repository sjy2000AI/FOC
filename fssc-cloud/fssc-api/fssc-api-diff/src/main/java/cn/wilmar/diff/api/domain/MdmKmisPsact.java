package cn.wilmar.diff.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 价差流程家乐氏可用活动单类型的价策单
 * @Author: xinpu
 * @Date: 2024-01-24 13:35
 * @Version: v1.0
 **/
@ApiModel(value = "MdmKmisPsact", description = "价差流程家乐氏可用活动单类型的价策单")
@TableName(value = "mdm_kmis_psact")
@Data
public class MdmKmisPsact extends BaseEntity implements Serializable {
    /** 序号 */
    @ApiModelProperty(value = "序号")
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 活动单id */
    @ApiModelProperty(value = "活动单id")
    private int actvApplyId;
    /** 活动单编号 */
    @ApiModelProperty(value = "活动单编号")
    private String actvApplyNo;
    /** 明细id */
    @ApiModelProperty(value = "明细id")
    private int billId;
    /** 明细编号 */
    @ApiModelProperty(value = "明细编号")
    private String billNo;
    /** 销售组织 */
    @ApiModelProperty(value = "销售组织")
    private String vkorg;
    /** 零售商系统代码：所属系统 */
    @ApiModelProperty(value = "零售商系统代码：所属系统")
    private String kdgrp;
    /** 所属系统名称 */
    @ApiModelProperty(value = "所属系统名称")
    private String ktext;
    /** 客户编码 */
    @ApiModelProperty(value = "客户编码")
    private String cust;
    /** 客户名称 */
    @ApiModelProperty(value = "客户名称")
    private String custTxt;
    /** 物料编码 */
    @ApiModelProperty(value = "物料编码")
    private String matnr;
    /** 物料名称 */
    @ApiModelProperty(value = "物料名称")
    private String maktx;
    /** 活动开始日期 */
    @ApiModelProperty(value = "活动开始日期")
    private Date beginDate;
    /** 活动结束日期 */
    @ApiModelProperty(value = "活动结束日期")
    private Date endDate;
    /** 原供价 */
    @ApiModelProperty(value = "原供价")
    private BigDecimal originalPrice;
    /** 现供价 */
    @ApiModelProperty(value = "现供价")
    private BigDecimal currentPrice;
    /** 预估销量（盒） */
    @ApiModelProperty(value = "预估销量（盒）")
    private BigDecimal salesBox;
    /** 费用金额 */
    @ApiModelProperty(value = "费用金额")
    private BigDecimal expenseAmount;
    /** 是否可用 */
    @ApiModelProperty(value = "是否可用")
    private Integer disabled;
    /** 日志序号 */
    @ApiModelProperty(value = "日志序号")
    private Long logId;
}