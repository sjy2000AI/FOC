package cn.wilmar.flowable.domain.vo;

import cn.wilmar.flowable.validate.ValidGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

@Data
@ApiModel("单据流程定义--请求参数")
public class FlowFormDefVo {

    @ApiModelProperty("单据流程定义id")
    @NotNull(message = "{defId}{E_PARA_NULL}", groups = {ValidGroup.Update.class, ValidGroup.Delete.class})
    private Integer defId;

    /**
     * 单据流程定义编码
     */
    @ApiModelProperty("单据流程定义编码")
    @NotNull(message = "单据流程定义编码必填", groups = {ValidGroup.Update.class, ValidGroup.Delete.class})
    private String defCode;

    @ApiModelProperty("单据id")
    private Integer formId;

    @ApiModelProperty("单据编码")
    private String formCode;

    @ApiModelProperty("单据名称")
    private String formName;

    @ApiModelProperty("组织ID(多值)")
    private List<OrgInfoVo> orgInfos = new ArrayList<>();

    @ApiModelProperty("流程编号")
    private String flowDefId;

    @ApiModelProperty("流程名称")
    private String flowDefName;

    @ApiModelProperty("流程来源系统")
    private String procSys;

    @ApiModelProperty("签收流程编号")
    private String signId;

    @ApiModelProperty("签收流程名称")
    private String signName;

}
