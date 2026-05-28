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
 * @description: 渠道类型客户
 * @date 2025/4/27 16:01
 */
@Data
@ApiModel(value = "渠道类型客户")
public class FormCustomerChannelType implements Serializable {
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
    @ApiModelProperty(value = "渠道类型编码")
    private String zzqdlx;
    @ApiModelProperty(value = "渠道类型")
    private String zdzqdms;
    private String zywxqd;
    private String zywxms;
    @ApiModelProperty(value = "是否有效", notes = "1:是，0:否")
    @JsonDeserialize(using = SapInvalidXFlagDeserializer.class)
    private Integer zzqddj;
    @ApiModelProperty(value = "SAP销量归属渠道", notes = "1:是，0:否")
    @JsonDeserialize(using = SapInvalidXFlagDeserializer.class)
    private Integer zzsapqdlx;

    private String kunnr;
    private String name1;
}
