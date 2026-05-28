package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.domain.CfgStacRefundMailRule;
import com.ruoyi.common.core.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 回款明细邮件抓取规则配置表DTO
 * @date 2025/3/17 14:17
 */
@ApiModel(value = "回款明细邮件抓取规则配置表DTO")
@Data
public class CfgStacRefundMailRuleDto extends CfgStacRefundMailRule implements Serializable {

    //生成serialUUID
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "所有抓取的字段")
    @Excel(name = "所有抓取的字段")
    private String allFetchFields;

    @ApiModelProperty(value = "必填抓取的字段")
    @Excel(name = "必填抓取的字段")
    private String requiredFetchFields;

}
