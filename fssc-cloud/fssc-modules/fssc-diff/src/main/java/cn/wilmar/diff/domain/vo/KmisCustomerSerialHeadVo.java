package cn.wilmar.diff.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Description: KMIS厂编表头数据
 * @Author: xinpu
 * @Date: 2024-01-26 14:36
 * @Version: v1.0
 **/
@ApiModel(value = "KmisCustomerSerialHeadVo", description = "KMIS厂编表头数据")
@Data
public class KmisCustomerSerialHeadVo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "销售组织", required = true)
    private String salesOrganization;

    @ApiModelProperty(value = "分销渠道", required = true)
    private String distributionChannel;

    @ApiModelProperty(value = "财年", required = true)
    private String year;

    @ApiModelProperty(value = "KMIS单据号", required = true)
    private String billId;
}
