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
 * @description: 关联企业
 * @date 2025/4/27 19:46
 */
@Data
@ApiModel(value = "关联企业")
public class FormCustomerRelatedCompany implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    @ApiModelProperty(value = "单号")
    private String businessId;
    @ApiModelProperty(value = "关联企业")
    private String glbus;
    @ApiModelProperty(value = "统一社会信用代码")
    private String zzbpuid;
    @ApiModelProperty(value = "是否黑名单")
    private String zzbblck;
    @ApiModelProperty(value = "是否窜货未处理")
    private String chwclX;
    @ApiModelProperty(value = "税收违法")
    private String taxwf;
    @ApiModelProperty(value = "严重违法")
    private String yzwf;
    @ApiModelProperty(value = "删除标识")
    private String delFlag;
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
