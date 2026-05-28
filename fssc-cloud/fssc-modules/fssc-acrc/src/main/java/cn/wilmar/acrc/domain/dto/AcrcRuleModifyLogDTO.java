package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.domain.AcrcFormRuleModifyLog;
import com.ruoyi.common.core.web.page.TableDataInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: AcrcRuleModifyLogDTO
 * @description: 智能对账系统配置修改日志
 * @author: guofeng5
 * @createAt: 2024-01-26 17:03
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-26 17:03
 * @comments: 智能对账系统配置修改日志
 * @version: V1.0
 */
@ApiModel(value = "AcrcRuleModifyLogDTO", description = "智能对账系统配置修改日志")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AcrcRuleModifyLogDTO {

    @ApiModelProperty(value = "申请人")
    private String applicant;

    @ApiModelProperty(value = "修改日志")
    private TableDataInfo<AcrcFormRuleModifyLog> list;
}