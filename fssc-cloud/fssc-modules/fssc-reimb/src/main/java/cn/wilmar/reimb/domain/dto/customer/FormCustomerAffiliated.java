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
 * @description: 客户挂靠信息
 * @date 2025/4/27 16:28
 */
@Data
@ApiModel(value = "收货地址：客户挂靠信息")
public class FormCustomerAffiliated implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String businessId;
    private String processId;
    private String assgnmId;
    private String bpHeader;
    private String zzuuid;
    private String zzdzfldm;
    @ApiModelProperty(value = "地址分类")
    private String zdzfldmms;
    private String zzdzlxdm;
    @ApiModelProperty(value = "地址类型")
    private String zdzlxdmms;
    private String zzglcomp;
    @ApiModelProperty(value = "管理分公司", notes = "收货地址下展示的管理分公司")
    private String vtextComp;
    @ApiModelProperty(value = "是否跨区域", notes = "1：跨区域，0：不跨区域")
    private Integer crossRegion;
    private String zzkunnr;
    private String name1Kunnr;
    private String zzkunnrwe;
    private String name1Kunwe;
    @ApiModelProperty(value = "联系人")
    private String zzlxr;
    @ApiModelProperty(value = "生效时间")
    private Date zzshxsj;
    private String zzsperz;
    @ApiModelProperty(value = "失效时间")
    private Date zzsxsj;
    @ApiModelProperty(value = "联系方式")
    private String zztelno;
    private String zzwVkorg;
    private String vtextVkorg;
    private String zzwVtweg;
    private String vtextVtweg;
    private String zzwYwx;
    private String zqyglfgs;
    private String zywxms;
    private String kvgr3;
    private String bezeiKvgr3;
    private String boVkorg;
}
