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
 * 客户公司代码层主数据
 *
 * @TableName mdm_customer_company
 */
@ApiModel(value = "客户公司代码层主数据")
@TableName(value = "mdm_customer_company")
@Data
public class MdmCustomerCompany extends BaseEntity implements Serializable {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 客户编码
     */
    @ApiModelProperty(value = "客户编码")
    private String kunnr;
    /**
     * 公司代码
     */
    @ApiModelProperty(value = "公司代码")
    private String bukrs;
    /**
     * 总帐中的统驭科目
     */
    @ApiModelProperty(value = "总帐中的统驭科目")
    private String akont;
    /**
     * 付款条件代码
     */
    @ApiModelProperty(value = "付款条件代码")
    private String zterm;
    /**
     * 备注-ZVAT发票
     */
    @ApiModelProperty(value = "备注-ZVAT发票")
    private String kverm;
    /**
     * 主记录的删除冻结（公司代码级）(0:正常;1:删除)
     */
    @ApiModelProperty(value = "主记录的删除冻结（公司代码级）", notes = "(0:正常1:删除)")
    private Integer nodel;
    /**
     * 对公司代码过帐冻结;(0:正常;1:删除)
     */
    @ApiModelProperty(value = "对公司代码过帐冻结", notes = "(0:正常;1:删除)")
    private Integer sperr;
    /**
     * 主记录删除标记(公司代码级)(0:正常;1:删除)
     */
    @ApiModelProperty(value = "主记录删除标记(公司代码级)", notes = "(0:正常1:删除)")
    private Integer loevm;


    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
