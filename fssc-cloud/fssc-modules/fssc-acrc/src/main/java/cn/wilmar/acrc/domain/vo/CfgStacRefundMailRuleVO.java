package cn.wilmar.acrc.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 自动清账邮件明细配置查询VO
 * @date 2025/3/5 15:11
 */
@Data
public class CfgStacRefundMailRuleVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("规则ID")
    private String ruleId;
    /**
     * 规则描述
     */
    @ApiModelProperty("规则描述")
    private String ruleDesc;
    /**
     * 邮箱文件夹ID
     */
    @ApiModelProperty("邮箱文件夹ID")
    private String folderId;
    /**
     * 邮件附件抓取类型
     */
    @ApiModelProperty("邮件附件抓取类型")
    private String attachFetchType;
    /**
     * 邮件附件抓取类型
     */
    @ApiModelProperty("邮件正文抓取类型")
    private String bodyFetchType;
}
