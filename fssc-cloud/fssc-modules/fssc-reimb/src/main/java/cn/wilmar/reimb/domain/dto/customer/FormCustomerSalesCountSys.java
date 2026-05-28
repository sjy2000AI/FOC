package cn.wilmar.reimb.domain.dto.customer;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 销量取数系统
 * @date 2025/4/27 15:51
 */
@Data
@ApiModel(value = "销量取数系统")
public class FormCustomerSalesCountSys implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String businessId;
    private String processId;
    private String assgnmId;
    private String bpHeader;
    private String spart;
    private String vtextSpart;
    private String vkorg;
    private String vtextVkorg;
    private String vtweg;
    private String vtextVtweg;
    @ApiModelProperty(value = "取数系统切换日期")
    private Date zzqhrq;
    @ApiModelProperty(value = "销量取数系统")
    private String zzxlqsxt;
    private String zzyshgbs;
}
