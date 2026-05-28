package cn.wilmar.reimb.domain.dto.customer;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 新旧户头关系
 * @date 2025/4/27 16:39
 */
@Data
@ApiModel(value = "客户关系-新旧户头关系")
public class FormCustomerOldNewAccount implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    @ApiModelProperty(value = "单号")
    private String businessId;
    @ApiModelProperty(value = "销售组织")
    private String vkorg;
    @ApiModelProperty(value = "销售组织描述")
    private String vtextVkorg;
    @ApiModelProperty(value = "业务线编码")
    private String zywx;
    @ApiModelProperty(value = "业务线编码描述")
    private String zywxms;
    @ApiModelProperty(value = "旧户头编码")
    private String accountOld;
    @ApiModelProperty(value = "旧户头名称")
    private String accountOldName;
    @ApiModelProperty(value = "新户头编码")
    private String accountNew;
    @ApiModelProperty(value = "新户头名称")
    private String accountNewName;
    @ApiModelProperty(value = "类型编码")
    private String accountTyCode;
    @ApiModelProperty(value = "类型")
    private String accountTy;
    @ApiModelProperty(value = "创建人")
    private String crbytxt;
    @ApiModelProperty(value = "审批生效时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date indateAp;
    @ApiModelProperty(value = "关系生效时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date indateFm;
    @ApiModelProperty(value = "关系失效时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date indateTo;
    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createAt;
    @ApiModelProperty(value = "创建人")
    private String createBy;
    @ApiModelProperty(value = "创建人姓名")
    private String createByTxt;
    @ApiModelProperty(value = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date modifyAt;
    @ApiModelProperty(value = "修改人")
    private String modifyBy;
    @ApiModelProperty(value = "修改人姓名")
    private String modifyByTxt;
}
