package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.api.domain.DiffFormBatchHead;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Description: 校验对账规则是否变更返回类
 * @Author: xinpu
 * @Date: 2024-03-28 11:01
 * @Version: v1.0
 **/
@ApiModel(value = "CheckBalanceRuleChangeDto", description = "校验对账规则是否变更返回类")
@Data
public class CheckBalanceRuleChangeDto implements Serializable {
    @ApiModelProperty(value = "是否有对账规则变更")
    private boolean changeRule;
    @ApiModelProperty(value = "新对账规则的业务表头数据")
    private DiffFormBatchHead batchHead;
    @ApiModelProperty(value = "已发起盘盈亏流程的订单号")
    private List<String> inventorySoData;
}