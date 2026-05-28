package cn.wilmar.reimb.domain.dto.customer;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 客户业务管理属性
 * @date 2025/4/27 15:26
 */
@ApiModel(value = "客户业务管理属性")
@Data
public class FormCustomerBussMgt implements Serializable {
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
    private String zywxyklx;
    private String zywxms;
    @ApiModelProperty(value = "餐饮营业所/渠道代码")
    private String zzcyqud;
    @ApiModelProperty(value = "餐饮营业所/渠道描述")
    private String zcyqudms;
    @ApiModelProperty(value = "特渠客户系统代码")
    private String zzkxtdm;
    @ApiModelProperty(value = "特渠客户系统描述")
    private String zkxtdmms;
    private String zzqdx;
    private String zzqdxms;
    private String zzyysdm;
    private String zyysdmms;
    private String zzsfysbz;
    private String zzyklx;
    private String zyklxms;
    private String zjxsdw;
    private String zjxsfjfl;
    private String zjxsdwms;
    private String zjxsfjflms;
    @ApiModelProperty(value = "经销商定位")
    private String ztjxsdw;
    @ApiModelProperty(value = "批发流通")
    private String zzpfltkh;
    @ApiModelProperty(value = "批发流通描述")
    private String zzpfltkhhms;
    @ApiModelProperty(value = "批发市场")
    private String zzpfsc;
    @ApiModelProperty(value = "批发市场描述")
    private String zzpfscms;
}
