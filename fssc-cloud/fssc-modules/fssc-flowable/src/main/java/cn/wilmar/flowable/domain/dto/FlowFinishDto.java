package cn.wilmar.flowable.domain.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.ruoyi.common.core.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 我的已办
 *
 * @author zhouming
 */
@Data
public class FlowFinishDto implements Serializable {

    @ApiModelProperty("流程实例ID")
    @Excel(name = "流程号", sort = 1)
    @TableId
    private String flowInstanceId;

    @ApiModelProperty("单据编号")
    @Excel(name = "单据编号", sort = 2)
    private String businessId;

    @ApiModelProperty("公司")
    @Excel(name = "公司", sort = 3)
    private String bukrs;

    @ApiModelProperty("公司名称")
    @TableField(exist = false)
    @Excel(name = "公司名称", sort = 4)
    private String bukrsTxt;

    @ApiModelProperty("单据id")
    @Excel(name = "单据id", sort = 5)
    private String formId;

    @ApiModelProperty("单据编码/流程类型")
    @Excel(name = "流程类型", sort = 6)
    private String formCode;

    @ApiModelProperty("单据编码/流程类型描述")
    @Excel(name = "流程类型描述", sort = 6)
    private String formCodeTxt;

    @ApiModelProperty("单据名称")
    @Excel(name = "流程类型名称", sort = 7)
    private String formName;

    @ApiModelProperty("业务类型")
    @Excel(name = "业务类型", sort = 8)
    private String businessType;

    @ApiModelProperty("业务类型描述")
    @Excel(name = "业务类型描述", sort = 9)
    private String businessTypeTxt;

    @ApiModelProperty("流程标题")
    @Excel(name = "流程描述", sort = 10)
    private String flowDisplayName;

    @ApiModelProperty("创建人")
    @Excel(name = "提单人", sort = 11)
    private String createBy;

    @ApiModelProperty("创建人名称")
    @Excel(name = "提单人名称", sort = 12)
    private String createByTxt;

    @ApiModelProperty("创建时间")
    @Excel(name = "提单时间", sort = 13, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty("申请人")
    @Excel(name = "申请人", sort = 14)
    private String applicant;

    @ApiModelProperty("申请人名称")
    @Excel(name = "申请人名称", sort = 15)
    private String applicantTxt;

    @ApiModelProperty("任务创建日期")
    @Excel(name = "任务创建日期", sort = 16, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private String taskCreatedAt;

    @ApiModelProperty("任务完成日期")
    @Excel(name = "任务完成日期", sort = 17, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private String taskCompletedAt;

    @ApiModelProperty("提交轮次")
    @Excel(name = "提交轮次", sort = 18)
    private Integer submitRound;

    @ApiModelProperty("流程状态")
    @Excel(name = "流程状态", sort = 19)
    private String status;

    @TableField(exist = false)
    @Excel(name = "流程状态描述", sort = 20)
    private String statusTxt;

    @ApiModelProperty("流程完成时间")
    @Excel(name = "流程完成时间", sort = 21, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date completedTime;

    @ApiModelProperty("流程取消时间")
    @Excel(name = "流程取消时间", sort = 22, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date canceledTime;

    @ApiModelProperty("节点id")
    private String nodeId;

    @ApiModelProperty("节点名称")
    private String nodeName;

    @ApiModelProperty("来源系统")
    private String systemId;

    @ApiModelProperty("任务类型(FSSC2.0才用)")
    private String taskType;

    @ApiModelProperty("已办总数")
    private BigDecimal total;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

}
