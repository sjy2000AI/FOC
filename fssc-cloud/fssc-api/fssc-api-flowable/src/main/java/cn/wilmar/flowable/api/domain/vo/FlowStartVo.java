package cn.wilmar.flowable.api.domain.vo;

import cn.wilmar.flowable.api.domain.FlowFormData;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;

/**
 * <p>发起流程请求参数<p>
 *
 * @author Tony
 * @date 2021-04-03
 */
@Data
@ApiModel("发起流程--请求参数")
public class FlowStartVo {

    @NotBlank(message = "{businessId}{E_PARA_NULL}")
    @ApiModelProperty("单据号")
    private String businessId;

    @ApiModelProperty("单据id")
    private Integer formId;

    @NotBlank(message = "{procType}{E_PARA_NULL}")
    @ApiModelProperty("单据编码")
    private String procType;

    @NotBlank(message = "{bukrs}{E_PARA_NULL}")
    @ApiModelProperty("公司编码")
    private String bukrs;

    @NotBlank(message = "{createBy}{E_PARA_NULL}")
    @ApiModelProperty("提单人")
    private String createBy;

    @ApiModelProperty("提单人名称")
    private String createByTxt;

    @NotBlank(message = "{applicant}{E_PARA_NULL}")
    @ApiModelProperty("申请人")
    private String applicant;

    @ApiModelProperty("申请人姓名")
    private String applicantTxt;

    @NotBlank(message = "{orgId}{E_PARA_NULL}")
    @ApiModelProperty("组织Id")
    private String orgId;

    @ApiModelProperty("业务类型")
    private String businessType;

    @ApiModelProperty("业务类型描述")
    private String businessTypeTxt;

    @ApiModelProperty("业务员(多值)")
    private List<String> saleEmployees;

    @ApiModelProperty("变量集合,json对象")
    private Map<String, Object> variables;

    @ApiModelProperty("流程表单的公共数据和流程参数")
    private FlowFormData flowFormData;
}
