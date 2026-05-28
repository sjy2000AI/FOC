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
 * @description: 创建客户时同步创建ZW地址结构
 * @date 2025/4/27 16:31
 */
@Data
@ApiModel(value = "创建客户时同步创建ZW地址结构")
public class FormCustomerZwaddr implements Serializable {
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
    private String zzuuid;
    private String zzcaCont;
    private String zzcaRegn;
    private String zzcaYwx;
    private String zzcdzblk;
    private String zzcdzcity;
    private String zzcdzcnt;
    private String zzcdzfl;
    private String zzcdzlx;
    private String zzcdzlxr;
    private String zzcdzstt;
    private String zzcdzstt2;
    private String zzcdztel;
    private String zzcdzxz;
    private String zzcglcom;
    private Date zzcvdfrm;
    private Date zzcvdto;
    private String landx;
    private String bezei;
    private String zzcityDes;
    private String zzcountyDes;
    private String zzxzms;
    private String vtextVkorg;
    private String vtextVtweg;
    private String zywxms;
    private String vtextComp;
    private String zdzfldmms;
    private String zdzlxdmms;
    private String zqyglfgs;
    private String street;
    private String seller;
    private String sellerName;
    private String deliveredBy;
    private String deliveredByName;
    private String nameDz;
    @ApiModelProperty(value = "管理分公司描述")
    private String zzcglcomDes;
    @ApiModelProperty(value = "高德POIID")
    private String amapPoiId;
    @ApiModelProperty(value = "经度")
    private String longitude;
    @ApiModelProperty(value = "纬度")
    private String latitude;
    private String boVkorg;
}
