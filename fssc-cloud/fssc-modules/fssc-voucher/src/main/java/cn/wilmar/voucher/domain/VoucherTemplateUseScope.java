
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

/**
 * 凭证模板使用范围表
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "凭证模板公司范围")
@TableName(value = "voucher_template_use_scope")
@Data
public class VoucherTemplateUseScope extends BaseEntity implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 凭证模板id
     */
    @ApiModelProperty(value = "凭证模板id")
    private Long templateId;

    /**
     * 核算主体编号
     */
    @ApiModelProperty(value = "核算主体编号")
    private String accountingCode;

    /**
     * 核算主体名称
     */
    @ApiModelProperty(value = "核算主体名称")
    private String accountingName;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}