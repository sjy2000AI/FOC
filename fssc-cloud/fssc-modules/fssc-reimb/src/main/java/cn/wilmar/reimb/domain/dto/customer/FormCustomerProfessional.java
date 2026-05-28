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
 * @description: 专业客户
 * @date 2025/4/27 15:58
 */
@Data
@ApiModel(value = "专业客户")
public class FormCustomerProfessional implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String businessId;
    private String processId;
    private String assgnmId;
    private String bpHeader;
    private String spart;
    private String vkorg;
    private String vtweg;
    private String zzzykh;
    private String zywxZykh;
    @ApiModelProperty(value = "是否冻结", notes = "0:是，1:否")
    @JsonDeserialize(using = SapInvalidXFlagDeserializer.class)
    private Integer zzykhdum;
    @ApiModelProperty(value = "专业客户描述")
    private String zzykhms;

    private String kunnr;

    private String name1;
    private String vtextVkorg;
    private String vtextVtweg;
    private String zywxms;
    private String del;
}
