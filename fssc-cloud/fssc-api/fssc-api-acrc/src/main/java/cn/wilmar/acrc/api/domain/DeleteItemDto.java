package cn.wilmar.acrc.api.domain;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.api.domain
 * @className: DeleteItemDto
 * @description: 用于标记删除的行项目
 * @author: guofeng5
 * @createAt: 2024-01-18 18:49
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-18 18:49
 * @comments: 用于标记删除的行项目
 * @version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "智能对账系统配置需要删除的行项目信息", description = "智能对账系统配置需要删除的行项目信息")
public class DeleteItemDto implements Serializable {
    /**
     * 要删除的行项目类型
     */
    @ApiModelProperty(value = "要删除的行项目类型", notes ="要删除的行项目类型，智能对账系统配置-联系人配置(RULE_CONTACTS),智能对账系统配置-清账规则(RULE_CA),账单时间、推送时间(RULE_TIME),对账规则(RULE_ITEM)")
    private String itemType;
    /**
     * 行项目编号
     */
    @ApiModelProperty(value = "行项目Id", notes ="行项目Id")
    private long id;
}