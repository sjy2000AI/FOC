package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.api.domain.DiffFormBatchHead;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 无法匹配流程确认对账规则更改入参类
 * @Author: xinpu
 * @Date: 2024-03-28 14:15
 * @Version: v1.0
 **/
@Data
public class ConfirmBalanceRuleVo implements Serializable{
    @ApiModelProperty(value = "是否变更对账规则")
    private boolean changeRule;
    @ApiModelProperty(value = "新对账规则的业务表头数据")
    private DiffFormBatchHead batchHead;
}