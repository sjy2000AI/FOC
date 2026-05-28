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
 * @description: 客户合作范围
 * @date 2025/4/27 16:58
 */
@Data
@ApiModel(value = "客户合作范围")
public class FormCustomerCooperScope implements Serializable {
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
    @ApiModelProperty(value = "订单产线编码")
    private String ddcxCode;
    @ApiModelProperty(value = "订单产线描述")
    private String ddcx;
    @ApiModelProperty(value = "归属项目组编码")
    private String gsxmzCode;
    @ApiModelProperty(value = "归属项目组")
    private String gsxmz;
    @ApiModelProperty(value = "管理品牌编码")
    private String glbrandCode;
    @ApiModelProperty(value = "管理品牌")
    private String glbrand;
    @ApiModelProperty(value = "营业所编码")
    private String plcbusCode;
    @ApiModelProperty(value = "营业所")
    private String plcbus;
    @ApiModelProperty(value = "县级城市编码")
    private String xjcityCode;
    @ApiModelProperty(value = "县级城市")
    private String xjcity;
    @ApiModelProperty(value = "客户系统")
    private String khxt;
    @ApiModelProperty(value = "状态")
    private String status;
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
