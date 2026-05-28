package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.api.domain.AcrcFormRuleItem;
import cn.wilmar.acrc.api.domain.AcrcFormRuleTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Project: fssc
 * @Package: cn.wilmar.acrc.domain
 * @Description: 智能对账系统配置封装Bean信息
 * @Author: guofeng5
 * @CreateAt: 2023-12-27 17:18
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2023-12-27 17:18
 * @Comments: 智能对账系统配置基础信息，用于查询参照明细数据返回
 * @version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AcrcRuleFormDTO", description = "智能对账系统配置基础信息，用于查询参照明细数据返回")
public class AcrcRuleFormDTO {
    //业务单号
    @ApiModelProperty(value = "业务单号",notes = "业务单号")
    private String businessId;
    //对账规则基础信息
    @ApiModelProperty(value = "对账规则基础信息",notes = "对账规则基础信息")
    private AcrcFormRuleBasis ruleBasis;
    //对账规则
    @ApiModelProperty(value = "对账规则",notes = "对账规则")
    private List<AcrcFormRuleItem> ruleItemList;

    //推送时间
    @ApiModelProperty(value = "推送时间", notes = "推送时间")
    private List<AcrcFormRuleTime> pushTimes;

    //账单时间
    @ApiModelProperty(value = "账单时间", notes = "账单时间", required = true)
    private List<AcrcFormRuleTime> billTimes;
}