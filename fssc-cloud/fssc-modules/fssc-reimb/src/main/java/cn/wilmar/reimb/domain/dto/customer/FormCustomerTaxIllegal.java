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
 * @description: 税收或严重违法情况
 * @date 2025/4/27 19:36
 */
@Data
@ApiModel(value = "税收或严重违法情况")
public class FormCustomerTaxIllegal implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    @ApiModelProperty(value = "单号")
    private String businessId;
    @ApiModelProperty(value = "新增日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date addDate;
    @ApiModelProperty(value = "列入日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date lrDate;
    @ApiModelProperty(value = "列入机关名称")
    private String lrJgmc;
    @ApiModelProperty(value = "列入原因")
    private String lrReason;
    @ApiModelProperty(value = "移除日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date delDate;
    @ApiModelProperty(value = "移除机关名称")
    private String delJgmc;
    @ApiModelProperty(value = "移除原因")
    private String delReason;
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
