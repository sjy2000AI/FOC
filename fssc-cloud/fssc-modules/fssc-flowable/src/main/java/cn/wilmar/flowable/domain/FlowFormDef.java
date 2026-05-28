package cn.wilmar.flowable.domain;

import cn.wilmar.flowable.validate.ValidGroup;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 单据流程相关操作
 *
 * @author zhouming
 * @TableName flow_form_def
 */
@TableName(value = "flow_form_def")
@Data
@ApiModel("单据流程定义")
public class FlowFormDef extends BaseEntity implements Serializable {

    @ApiModelProperty("单据流程定义id")
    @NotNull(message = "{defId}{E_PARA_NULL}", groups = {ValidGroup.Update.class, ValidGroup.Delete.class})
    @TableId(type = IdType.AUTO)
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
    private String orgId;

    @ApiModelProperty("组织名称")
    private String orgName;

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

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", defId=").append(defId);
        sb.append(", defCode=").append(defCode);
        sb.append(", formCode=").append(formCode);
        sb.append(", formName=").append(formName);
        sb.append(", orgId=").append(orgId);
        sb.append(", orgName=").append(orgName);
        sb.append(", flowDefId=").append(flowDefId);
        sb.append(", flowDefName=").append(flowDefName);
        sb.append(", procSys=").append(procSys);
        sb.append(", signId=").append(signId);
        sb.append(", signName=").append(signName);
        sb.append(", createBy=").append(getCreateBy());
        sb.append(", createTime=").append(getCreateTime());
        sb.append(", updateBy=").append(getUpdateBy());
        sb.append(", updateTime=").append(getUpdateTime());
        sb.append(", serialVersionUID=").append(serialVersionUID);
        sb.append("]");
        return sb.toString();
    }

}