package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.domain.StacFormBillFeeItem;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Description: 账扣费用数据Dto类
 * @Author: xinpu
 * @Date: 2026-03-02 15:14
 * @Version: v1.0
 **/
@ApiModel(value = "账扣费用数据Dto类")
@Data
public class StacBillFeeDto {
    @ApiModelProperty("账扣费用公共表头数据")
    @Valid
    @NotNull(message = "{head}{canNotEmpty}")
    private CommCcpHead commCcpHead;
    
    @ApiModelProperty("账扣费用行项目数据")
    @Valid
    @NotEmpty(message = "{items}{canNotEmpty}")
        private List<StacFormBillFeeItem> items;
}