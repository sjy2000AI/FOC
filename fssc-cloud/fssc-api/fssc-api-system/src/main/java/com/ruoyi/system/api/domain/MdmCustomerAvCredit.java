package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 客户信贷范围账期控制类型关系表
 * @author : guof
 * @date : 2024-3-9
 */
@ApiModel(value = "MdmCustomerAvCredit",description = "客户信贷范围账期控制类型关系")
@TableName(value ="mdm_customer_av_credit")
@Data
public class MdmCustomerAvCredit extends BaseEntity implements Serializable {
    /** 自增id */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "自增ID")
    private Long id;

    /** 客户号 */
    @ApiModelProperty(value = "客户号")
    private String kunnr ;
    /** 公司代码 */
    @ApiModelProperty(value = "公司代码")
    private String bukrs ;
    /** 信贷控制范围 */
    @ApiModelProperty(value = "信贷控制范围")
    private String kkber ;
    /** AV单账期控制 */
    @ApiModelProperty(value = "AV单账期控制")
    private String zqctrl ;
    /** SAP中最后修改时间 */
    @ApiModelProperty(value = "SAP中最后修改时间")
    private Date mddat ;
    /** 币种 */
    @ApiModelProperty(value = "币种")
    private String dbwae ;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}