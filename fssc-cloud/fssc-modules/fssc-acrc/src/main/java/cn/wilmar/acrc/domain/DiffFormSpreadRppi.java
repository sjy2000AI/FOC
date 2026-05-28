package cn.wilmar.acrc.domain;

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

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 价差价策单信息
 * @Author: xinpu
 * @Date: 2024-01-22 17:45
 * @Version: v1.0
 **/
@ApiModel(value = "DiffFormSpreadRppi", description = "价差价策单信息")
@TableName(value = "diff_form_spread_rppi")
@Data
public class DiffFormSpreadRppi extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value= "序号")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value= "业务单号", notes = "差异数据匹配key")
    private String businessId;

    @ApiModelProperty(value= "行项目编号")
    private Integer itemNum;

    @ApiModelProperty(value= "价策单号")
    @Excel(name = "价策单号")
    private String priceNo;

    @ApiModelProperty(value= "价策单金额")
    @Excel(name = "价策单金额")
    private BigDecimal amountSum;

    @ApiModelProperty(value= "价策单已使用总金额")
    @Excel(name = "已使用总金额")
    private BigDecimal sumUsedAmount;

    @ApiModelProperty(value= "可用金额")
    @Excel(name = "可用金额")
    @TableField(exist = false)
    private BigDecimal availableAmount;

    @ApiModelProperty(value= "本次占用金额")
    @Excel(name = "本次占用金额")
    private BigDecimal currAmount;

    @ApiModelProperty(value= "申请时间")
    @Excel(name = "开始日期", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date createAt;

    @ApiModelProperty(value= "审批结束时间")
    @Excel(name = "结束日期", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date closeAt;

    @ApiModelProperty(value= "流程占用金额")
    private BigDecimal procUsedAmount;

    @ApiModelProperty(value= "物料编码")
    @Excel(name = "物料编码")
    private String matnr;

    @ApiModelProperty(value= "物料名称")
    @Excel(name = "物料名称")
    private String maktx;

    @ApiModelProperty(value= "客户代码")
    private String cust;

    @ApiModelProperty(value= "客户名称")
    private String custTxt;

    @ApiModelProperty(value= "基准ka价-箱")
    @Excel(name = "基准ka价-箱")
    private BigDecimal kaBasicBox;

    @ApiModelProperty(value= "特供ka价-箱")
    @Excel(name = "特供ka价-箱")
    private BigDecimal kaSpecialBox;

    @ApiModelProperty(value= "基准ka价-瓶")
    @Excel(name = "基准ka价-瓶")
    private BigDecimal kaBasicBottle;

    @ApiModelProperty(value= "特供ka价-瓶")
    @Excel(name = "特供ka价-瓶")
    private BigDecimal kaSpecialBottle;

    @ApiModelProperty(value= "分公司承担")
    @Excel(name = "分公司承担")
    private BigDecimal y601;

    @ApiModelProperty(value= "限量")
    @Excel(name = "限量")
    private BigDecimal psLimit;

    @ApiModelProperty(value= "是否标记删除")
    @Excel(name = "是否标记删除")
    private int deleteFlag;
    
    @ApiModelProperty(value= "本次占用数量")
    @Excel(name = "本次占用数量")
    private BigDecimal currentQuantity;

    @ApiModelProperty(value = "差异数据分组编码", notes = "差异数据匹配key")
    private Integer groupNo;

    @ApiModelProperty(value = "差异数据物料号", notes = "差异数据匹配key")
    private String procMrtl;
}