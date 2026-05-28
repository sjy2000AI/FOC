package cn.wilmar.flowable.api.domain;

import cn.wilmar.flowable.api.domain.vo.FlowNodeInfoVo;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.annotation.Excel;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @author zhouming
 * @description 流程实例表
 * @TableName flow_instance
 */
@TableName(value = "flow_instance")
@Data
public class FlowInstance implements Serializable {

    @Excel(name = "单据号", sort = 1)
    private String businessId;

    @TableId
    @Excel(name = "流程号", sort = 2)
    private String flowInstanceId;

    @Excel(name = "公司", sort = 3)
    private String bukrs;

    @TableField(exist = false)
    @Excel(name = "公司名称", sort = 4)
    private String bukrsTxt;

    @Excel(name = "流程描述", sort = 5)
    private String flowDisplayName;

    @Excel(name = "流程类型", sort = 6)
    private String formCode;

    @TableField(exist = false)
    @Excel(name = "流程类型描述", sort = 6)
    private String formCodeTxt;

    @Excel(name = "表单名称", sort = 7)
    private String formName;

    @Excel(name = "单据id", sort = 8)
    private Integer formId;

    @Excel(name = "业务类型", sort = 9)
    private String businessType;

    @Excel(name = "业务类型描述", sort = 10)
    private String businessTypeTxt;

    @Excel(name = "提单人", sort = 11)
    private String createBy;

    @Excel(name = "提单人名称", sort = 12)
    private String createByTxt;

    @Excel(name = "提单时间", sort = 13)
    private Date createTime;

    @Excel(name = "申请人", sort = 14)
    private String applicant;

    @Excel(name = "申请人名称", sort = 15)
    private String applicantTxt;

    @Excel(name = "审批链ID", sort = 16)
    private String flowDefId;

    @Excel(name = "审批链名称", sort = 17)
    private String flowDefName;

    @Excel(name = "提交轮次", sort = 18)
    private Integer submitRound;

    @Excel(name = "流程状态", sort = 19)
    private String status;

    @TableField(exist = false)
    @Excel(name = "流程状态描述", sort = 20)
    private String statusTxt;

    @Excel(name = "审批完成时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 21)
    private Date completedTime;

    @Excel(name = "作废时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 22)
    private Date canceledTime;

    @Excel(name = "签收流程ID", sort = 23)
    private String signId;

    @Excel(name = "签收流程名称", sort = 24)
    private String signName;

    @TableField(exist = false)
    private FlowNodeInfoVo currentNode;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
