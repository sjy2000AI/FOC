package cn.wilmar.reimb.domain.dto.customer;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 经营范围
 * @date 2025/4/27 14:50
 */
@ApiModel(value = "经营范围")
@Data
public class FormCustomerJyfw {
    private Long id;
    private String businessId;
    private String processId;
    private String bpHeader;
    @ApiModelProperty(value = "经营范围")
    private String zzbzsop;
    private String zzbzscopf;
}
