package cn.wilmar.acrc.domain.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: ContractDeductionFilterVO
 * @Description: 合同条款扣费报表查询参数VO
 * @Author: yangmingrui
 * @CreateAt: 2025-08-23 10:57
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-08-23 10:57
 * @Comments: 合同条款扣费报表查询参数VO
 * @version: V1.0
 */
@Data
@ApiModel("合同条款扣费报表查询参数VO")
public class ContractDeductionFilterVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("销售组织编码：不能超1000个")
    private List<String> salesOrgList;

    @ApiModelProperty("系统编码：不能超1000个")
    private List<String> sysList;

    @ApiModelProperty("合同条款编号：支持模糊")
    private String contractTermsId;

    @ApiModelProperty("内部审批编号：支持模糊")
    private String orderId;

    @ApiModelProperty("日期区间")
    private List<String> dateList;

    // 内部参数：合同有效期的：开始时间，结束时间
    @ApiModelProperty(value = "合同有效期的：开始日期")
    @JsonIgnore
    private Date startDate;

    @ApiModelProperty(value = "合同有效期的：结束日期")
    @JsonIgnore
    private Date endDate;

}
