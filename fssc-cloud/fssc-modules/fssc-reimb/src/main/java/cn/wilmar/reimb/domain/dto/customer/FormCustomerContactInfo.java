package cn.wilmar.reimb.domain.dto.customer;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 联系人信息
 * @date 2025/4/27 16:05
 */
@Data
@ApiModel(value = "联系人信息")
public class FormCustomerContactInfo implements Serializable {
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
    private String zzlxrzw;
    @ApiModelProperty(value = "职务描述")
    private String zlxrzwms;
    private String zywxlxr;
    private String zywxms;
    @ApiModelProperty(value = "姓名")
    private String zzlxname;
    @ApiModelProperty(value = "电子邮箱")
    private String zzpfort;
    @ApiModelProperty(value = "手机号")
    private String zztelf2;
    @ApiModelProperty(value = "联系电话")
    private String zztelnumb;

    private String kunnr;
    private String name1;
    @ApiModelProperty(value = "出生年月")
    private String csny;
    @ApiModelProperty(value = "社会关系")
    private String shgx;
}
