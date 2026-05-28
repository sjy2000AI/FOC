package cn.wilmar.flowable.domain.vo;

import cn.wilmar.flowable.validate.ValidGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
@ApiModel("节点信息配置定义--请求参数")
public class FlowCfgNodeInfoVo {

    @ApiModelProperty("ID")
    @NotNull(message = "ID必填", groups = {ValidGroup.Update.class, ValidGroup.Delete.class})
    private Long id;

    @ApiModelProperty("表单ID")
    @NotNull(message = "表单ID必填", groups = {ValidGroup.Create.class, ValidGroup.Update.class, ValidGroup.Delete.class})
    private Integer formId;

    @ApiModelProperty("OA流程定义ID")
    private String flowDefId;

    @ApiModelProperty("节点ID")
    private String taskNodeId;

    @ApiModelProperty("节点名称")
    private String taskNodeName;

    @ApiModelProperty("是否移动审批(false; true)")
    private boolean isMobile;

    @ApiModelProperty("审批节点提交前校验接口地址")
    private String fsscCheckRule;

    @ApiModelProperty("创建者")
    private String createBy;

    @ApiModelProperty("创建时间")
    private Date createTime;

    @ApiModelProperty("更新者")
    private String updateBy;

    @ApiModelProperty("更新时间")
    private Date updateTime;

    public void setMobile(boolean mobile) {
        isMobile = mobile;
    }

    public boolean getIsMobile() {
        return isMobile;
    }

}
