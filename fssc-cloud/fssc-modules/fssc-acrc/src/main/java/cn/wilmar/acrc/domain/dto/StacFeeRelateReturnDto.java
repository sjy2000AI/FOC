package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.domain.StacFormBillFeeItem;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Description: 账扣费用关联返还数据Dto
 * @Author: xinpu
 * @Date: 2026-03-11 13:20
 * @Version: v1.0
 **/
@Data
@ApiModel("账扣费用关联返还数据Dto")
public class StacFeeRelateReturnDto {
    @ApiModelProperty("勾选的费用明细数据")
    @Valid
    @NotNull
    List<StacFormBillFeeItem> items;

    @ApiModelProperty("勾选的关联返还数据")
    @Valid
    @NotNull
    List<StacFormBillFeeItem> relateItems;
}