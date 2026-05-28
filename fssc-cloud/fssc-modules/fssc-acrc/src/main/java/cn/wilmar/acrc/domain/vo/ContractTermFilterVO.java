package cn.wilmar.acrc.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: ContractTermFilterVO
 * @Description: 合同条款查询参数
 * @Author: yangmingrui
 * @CreateAt: 2025-07-15 9:37
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-07-15 9:37
 * @Comments: 合同条款查询参数
 * @version: V1.0
 */
@Data
@ApiModel("合同条款查询参数VO")
public class ContractTermFilterVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("销售组织")
    private String vkorg;

    @ApiModelProperty("系统")
    private String sys;

    @ApiModelProperty("账单扣费名称")
    private String fymc;

    @ApiModelProperty("合同扣费区间")
    @Valid
    @NotNull(message = "{contractDateRnage}{canNotEmpty}")
    private List<String> dateList;

    @ApiModelProperty("厂编")
    private String csCode;

    @ApiModelProperty(value = "扣款方式")
    private String deductType;
    
    @ApiModelProperty(value = "内部审批单号")
    private String orderId;
    
    @ApiModelProperty(value = "合同条款编号")
    private String contractTermsId;
    
    @ApiModelProperty(value = "合同条款附加编号")
    private String contractTermsSubId;
}
