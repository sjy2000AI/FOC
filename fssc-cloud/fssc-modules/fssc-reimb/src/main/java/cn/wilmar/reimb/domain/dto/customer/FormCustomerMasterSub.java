package cn.wilmar.reimb.domain.dto.customer;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ruoyi.common.core.config.jackson.SapInvalidXFlagDeserializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 主子客户
 * @date 2025/4/27 15:54
 */
@Data
@ApiModel(value = "客户关系-主子关系")
public class FormCustomerMasterSub implements Serializable {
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
    private String zzkunn2;
    @ApiModelProperty(value = "子客户名称")
    private String name1Kunn2;
    private String zywxrel;
    private String zywxms;
    private String zzloevm;

    private String zzkunn1;
    @ApiModelProperty(value = "主客户名称")
    private String name1Kunn1;
    //主客户类型
    @ApiModelProperty(value = "主客户类型")
    private String typKunn1;
    //子客户类型
    @ApiModelProperty(value = "子客户类型")
    private String typKunn2;
    //是否独立核算
    @ApiModelProperty(value = "是否独立核算", notes = "1:是，0:否")
    @JsonDeserialize(using = SapInvalidXFlagDeserializer.class)
    private Integer dlhsX;
}
