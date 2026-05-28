package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 票折流程活动单数据
 * @author xinpu
 * @TableName diff_form_bill_act
 */
@ApiModel("票折流程活动单数据")
@TableName(value = "diff_form_bill_act")
@Data
public class DiffFormBillAct extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("自增序号")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("业务单号")
    private String businessId;

    @ApiModelProperty("行项目序号")
    private BigDecimal itemIndex;

    @ApiModelProperty("act&cbpa单号")
    private String actNo;

    @ApiModelProperty("act&cbpa明细编码")
    private String actDetailNo;

    @ApiModelProperty("申请部门")
    private String appDepartment;

    @ApiModelProperty("申请人")
    private String applicant;

    @ApiModelProperty("系统")
    private String sysTxt;

    @ApiModelProperty("预算金额")
    private BigDecimal actAmount;

    @ApiModelProperty("剩余可用金额")
    private BigDecimal lastAmount;

    @ApiModelProperty("本次占用金额")
    private BigDecimal actCurrAmount;

    @ApiModelProperty("费用投入大类")
    private String bigBudgetId;

    @ApiModelProperty("费用投入大类名称")
    private String bigBudgetTxt;

    @ApiModelProperty("费用投入中类")
    private String middleBudgetId;

    @ApiModelProperty("费用投入中类名称")
    private String middleBudgetTxt;

    @ApiModelProperty("费用投入小类")
    private String littleBudgetId;

    @ApiModelProperty("费用投入小类名称")
    private String littleBudgetTxt;

    @ApiModelProperty("产线")
    private String productLine;

    @ApiModelProperty("产线名称")
    private String productLineTxt;

    @ApiModelProperty("品牌")
    private String brand;

    @ApiModelProperty("品种")
    private String variety;

    @ApiModelProperty("规格")
    private String specifications;

    @ApiModelProperty("渠道")
    private String channel;

    @ApiModelProperty("归属项目组")
    private String projGroupTxt;

    @ApiModelProperty("活动开始日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date actStartDate;

    @ApiModelProperty("活动结束日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date actEndDate;

    @ApiModelProperty("营销活动主要内容")
    private String actContent;
}