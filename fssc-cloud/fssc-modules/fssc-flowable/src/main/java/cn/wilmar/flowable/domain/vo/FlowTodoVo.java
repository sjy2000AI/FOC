package cn.wilmar.flowable.domain.vo;

import com.ruoyi.common.core.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 流程代办列表数据
 *
 * @author zhouming
 */
@Data
@ApiModel("流程代办列表")
public class FlowTodoVo {

    @ApiModelProperty("流程实例ID")
    @Excel(name = "流程号", sort = 3)
    private String processId;

    @ApiModelProperty("任务Id")
    @Excel(name = "任务Id", sort = 4)
    private String taskId;

    @ApiModelProperty("代办天数")
    @Excel(name = "代办天数", sort = 1)
    private String todoDays;

    @ApiModelProperty("单据号")
    @Excel(name = "单据号", sort = 2)
    private String businessId;

    @ApiModelProperty("公司")
    @Excel(name = "公司", sort = 5)
    private String bukrs;

    @ApiModelProperty("公司描述")
    @Excel(name = "公司描述", sort = 6)
    private String bukrsTxt;

    @ApiModelProperty("单据id")
    @Excel(name = "单据id", sort = 7)
    private Integer formId;

    @ApiModelProperty("单据编码")
    @Excel(name = "流程类型", sort = 8)
    private String formCode;

    @ApiModelProperty("单据编码描述")
    @Excel(name = "单据编码描述", sort = 9)
    private String formCodeTxt;

    @ApiModelProperty("单据描述")
    @Excel(name = "流程类型描述", sort = 10)
    private String formName;

    @ApiModelProperty("移动端分组ID")
    private String formCategory;

    @ApiModelProperty("业务类型")
    @Excel(name = "业务类型", sort = 11)
    private String businessType;

    @ApiModelProperty("业务类型描述")
    @Excel(name = "业务类型描述", sort = 12)
    private String businessTypeTxt;

    @ApiModelProperty("流程描述")
    @Excel(name = "流程描述", sort = 13)
    private String flowDisplayName;

    @ApiModelProperty("提单人")
    @Excel(name = "提单人", sort = 14)
    private String submitor;

    @ApiModelProperty("提单人描述")
    @Excel(name = "提单人描述", sort = 15)
    private String submitorTxt;

    @ApiModelProperty("单据提交时间")
    @Excel(name = "单据提交时间", sort = 16, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private String submitTime;

    @ApiModelProperty("任务创建人")
    @Excel(name = "任务创建人", sort = 17)
    private String createBy;

    @ApiModelProperty("任务创建人名称")
    @Excel(name = "任务创建人名称", sort = 18)
    private String createByTxt;

    @ApiModelProperty("任务创建时间(用于回传后台)")
    private String createTime;

    @ApiModelProperty("任务创建日期")
    @Excel(name = "任务创建日期", sort = 19, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private String taskCreatedAt;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("当前节点")
    private String nodeId;

    @ApiModelProperty("当前节点名称")
    private String nodeName;

    @ApiModelProperty("当前节点类型")
    private String nodeType;

    @ApiModelProperty("来源系统")
    private String systemId;

    @ApiModelProperty("是否移动端, Y-是, N-否")
    private String isMobile;

    @ApiModelProperty("付款金额")
    private String paymentAmount;

    @ApiModelProperty("币种")
    private String currency;

    @ApiModelProperty("币种描述")
    private String currencyTxt;

    @ApiModelProperty("任务类型(FSSC2.0待办才用)")
    private String taskType;

    @ApiModelProperty(value = "优先级顺序")
    private int priorityOrder;

    @ApiModelProperty(value = "任务节点类型，标识特殊节点：加签、转办等")
    private String taskNodeType;

}
