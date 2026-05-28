package cn.wilmar.voucher.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * 凭证模板内容表
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "凭证模板内容")
@TableName("voucher_template_content")
@Data
public class VoucherTemplateContent extends BaseEntity implements Serializable {

    /**
     * 模板id
     */
    @TableId(value = "template_id", type = IdType.NONE)
    @ApiModelProperty(value = "模板id")
    private Long templateId;

    /**
     * 模板内容
     */
    @TableField("content")
    @ApiModelProperty(value = "模板内容")
    private String content;
    /**
     * 字段规则
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "字段规则")
    private List<VoucherFieldRule> voucherFieldRuleList;

    /**
     * 通用规则
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "通用规则")
    private List<VoucherCommonRule> voucherCommonRuleList;
}