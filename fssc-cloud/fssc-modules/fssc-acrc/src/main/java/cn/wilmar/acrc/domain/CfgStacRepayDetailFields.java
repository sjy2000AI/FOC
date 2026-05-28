package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;

/**
 * 回款明细结构化数据配置表
 *
 * @TableName cfg_stac_repay_detail_fields
 */
@TableName(value = "cfg_stac_repay_detail_fields")
@Data
public class CfgStacRepayDetailFields extends BaseEntity implements Serializable {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 规则ID
     */
    @ApiModelProperty("规则ID")
    private String ruleId;
    /**
     * 配置字段
     */
    @ApiModelProperty("配置字段")
    @NotEmpty(message = "{configId}{canNotEmpty}")
    private String configId;
    /**
     * 配置字段名称
     */
    @ApiModelProperty("配置字段名称")
    private String configName;
    /**
     * 配置内容
     */
    @ApiModelProperty("配置内容")
    @NotEmpty(message = "{configContent}{canNotEmpty}")
    private String configContent;

    /**
     * 是否必填
     */
    @ApiModelProperty(value = "是否必填", notes = "0:是 1:否")
    private int required;

    /**
     * 删除标记
     */
    @ApiModelProperty(value = "删除标记", notes = "0:正常 1:删除")
    private int deleteFlag;
}
