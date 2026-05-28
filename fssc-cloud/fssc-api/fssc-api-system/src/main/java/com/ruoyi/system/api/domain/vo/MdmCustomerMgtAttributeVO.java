package com.ruoyi.system.api.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 客户管理属性
 * @date 2024/5/8 15:38
 */
@ApiModel(value = "客户管理属性")
@Data
public class MdmCustomerMgtAttributeVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 6041401426314154128L;
    /**
     * 客户编号
     */
    @ApiModelProperty(value = "客户编号")
    private String kunnr;
    /**
     * 销售组织
     */
    @ApiModelProperty(value = "销售组织")
    private String vkorg;
    /**
     * 分销渠道
     */
    @ApiModelProperty(value = "分销渠道")
    private String vtweg;
    /**
     * 业务线编码
     */
    @ApiModelProperty(value = "业务线编码")
    private String zywx;
    /**
     * 油化客户类型代码
     */
    @ApiModelProperty(value = "油化客户类型代码")
    private String zyklx;
    /**
     * 客户系统代码
     */
    @ApiModelProperty(value = "客户系统代码")
    private String zkxtdm;
    /**
     * 唯一营业所标记
     */
    @ApiModelProperty(value = "唯一营业所标记")
    private String zsfysbz;
    /**
     * 餐饮营业所/渠道
     */
    @ApiModelProperty(value = "餐饮营业所/渠道")
    private String zcyqud;
    /**
     * 渠道线
     */
    @ApiModelProperty(value = "渠道线")
    private String zqdx;
    /**
     * 营业所代码
     */
    @ApiModelProperty(value = "营业所代码")
    private String zyysdm;
    /**
     * 经销商定位
     */
    @ApiModelProperty(value = "经销商定位")
    private String zjxsdw;
    /**
     * 经销商分级分类
     */
    @ApiModelProperty(value = "经销商分级分类")
    private String zjxsfjfl;
    /**
     * 客户小类
     */
    @ApiModelProperty(value = "客户小类")
    private String zkhxldm;
    /**
     * 客户大类
     */
    @ApiModelProperty(value = "客户大类")
    private String zkhdldm;

}
