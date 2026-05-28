package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.config.jackson.ArrayToStringDeserializer;
import com.ruoyi.common.core.config.jackson.CommaSeparatedStringSerializer;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 回款明细邮件抓取规则配置表
 *
 * @TableName cfg_stac_refund_mail_rule
 */
@TableName(value = "cfg_stac_refund_mail_rule")
@Data
public class CfgStacRefundMailRule extends BaseEntity implements Serializable {
    @Serial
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
    @Excel(name = "规则ID")
    private String ruleId;
    /**
     * 规则描述
     */
    @ApiModelProperty("规则描述")
    @Excel(name = "规则描述")
    private String ruleDesc;
    /**
     * 邮箱文件夹ID
     */
    @ApiModelProperty("邮箱文件夹ID")
    @Excel(name = "邮箱文件夹ID")
    @NotEmpty(message = "{folderId}{canNotEmpty}")
    private String folderId;

    @ApiModelProperty("邮箱文件夹名称")
    @Excel(name = "邮箱文件夹名称")
    private String folderTxt;
    /**
     * 邮件抓取区域ID
     */
    @ApiModelProperty("邮件附件抓取类型")
    @JsonDeserialize(using = ArrayToStringDeserializer.class)
    @JsonSerialize(using = CommaSeparatedStringSerializer.class)
    private String attachFetchType;

    @ApiModelProperty("邮件附件抓取类型描述")
    @TableField(exist = false)
    @Excel(name = "邮件附件抓取类型")
    private String attachFetchTypeTxt;
    /**
     * 邮件抓取的对象类型
     */
    @ApiModelProperty("邮件正文抓取类型")
    @JsonDeserialize(using = ArrayToStringDeserializer.class)
    @JsonSerialize(using = CommaSeparatedStringSerializer.class)
    private String bodyFetchType;

    @ApiModelProperty("邮件正文抓取类型描述")
    @TableField(exist = false)
    @Excel(name = "邮件正文抓取类型")
    private String bodyFetchTypeTxt;
    /**
     * 邮件抓取的区间
     */
    @ApiModelProperty("邮件抓取的区间")
    private String fetchRangeId;

    @ApiModelProperty("AI大模型提示词ID")
    @Excel(name = "AI大模型提示词ID")
    private String aiPrompt;

    @ApiModelProperty("AI大模型提示词描述")
    @Excel(name = "AI大模型提示词描述")
    private String aiPromptTxt;

    @ApiModelProperty("SAP匹配逻辑")
    private Integer sapMatchType;

    @ApiModelProperty("SAP匹配逻辑描述")
    @Excel(name = "SAP匹配逻辑")
    private String sapMatchTypeTxt;
    /**
     * 删除标记
     */
    @ApiModelProperty(value = "删除标记", notes = "0:正常 1:删除")
    private int deleteFlag;

    @TableField(exist = false)
    @Valid
    private List<CfgStacRepayDetailFields> fields;
}
