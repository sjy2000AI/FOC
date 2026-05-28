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

/**
 * 客户主子关系
 *
 * @TableName mdm_customer_relationship
 */
@ApiModel(value = "客户主子关系")
@TableName(value = "mdm_customer_relationship")
@Data
public class MdmCustomerRelationship extends BaseEntity implements Serializable {
    /**
     * 自增id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 一级客户编码
     */
    @ApiModelProperty(value = "一级客户编码")
    private String zykunnr;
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
     * 二级客户编码
     */
    @ApiModelProperty(value = "二级客户编码")
    private String zekunnr;
    /**
     * 删除标记((0:正常;1:删除))
     */
    @ApiModelProperty(value = "删除标记", notes = "(0:正常1:删除)")
    private Integer zloevm;


    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
