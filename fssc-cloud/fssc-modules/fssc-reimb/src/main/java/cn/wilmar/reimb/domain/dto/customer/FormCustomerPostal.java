package cn.wilmar.reimb.domain.dto.customer;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 收货地址
 * @date 2025/4/27 14:54
 */
@ApiModel(value = "客户收货地址")
@Data
public class FormCustomerPostal {
    private Long id;
    private String businessId;
    private String processId;
    private String addrno;
    private String bpHeader;
    private String adNation;
    private String building;
    private String chckstatu;
    private String city1;
    private String coName;
    private String ctyCode;
    private String defltcomm;
    @ApiModelProperty(value = "区")
    private String district;
    private String dlvsrvNr;
    private String dlvsrvTy;
    private String dontuseP;
    private String dontuseS;
    private String flaggroup;
    private String floor;
    private String homeCity;
    private String houseNr1;
    private String houseNr2;
    private String languCom;
    private String sptxt;
    private String location;
    private String mcCity1;
    private String mcStreet;
    private String persAddr;
    private String poboxCty;
    private String poboxLby;
    private String poboxLoc;
    private String poboxNum;
    private String postCod1;
    private String postCod2;
    private String postCod3;
    private String poBox;
    private String refPosta;
    private String landx;
    private String refPstal;
    private String regiogrou;
    private String rfePost;
    @ApiModelProperty(value = "省")
    private String bezei;
    private String rfePosta;
    private String rfePostl;
    private String rfePstal;
    private String rfPostal;
    private String roomnum;
    private String sort1Ad;
    private String sort2Ad;
    @ApiModelProperty(value = "街道")
    private String street;
    private String strsuppl1;
    private String strsuppl2;
    private String strsuppl3;
    private String taxjurcod;
    private String timeZone;
    private String zzcity;
    @ApiModelProperty(value = "市")
    private String zzcityDes;
    private String zzcounty;
    @ApiModelProperty(value = "县")
    private String zzcountyDes;
    private String zzhucedz;
    private String zzhucedz2;
    private String zzxz;
    @ApiModelProperty(value = "镇")
    private String zzxzms;
    private String zshbs;
    private String zzxcqbs;
    private String zzxcqbsms;
    private String streetf;
    @ApiModelProperty(value = "高德POIID")
    private String amapPoiId;
    @ApiModelProperty(value = "经度")
    private String longitude;
    @ApiModelProperty(value = "纬度")
    private String latitude;
    //详细地址：street+location拼接
    @ApiModelProperty(value = "详细地址")
    private String detailAddr;
    //行政区域 eg: 广东省/深圳市/南山区/粤海街道/科技园社区
    @ApiModelProperty(value = "行政区域")
    private String administrativeArea;
}
