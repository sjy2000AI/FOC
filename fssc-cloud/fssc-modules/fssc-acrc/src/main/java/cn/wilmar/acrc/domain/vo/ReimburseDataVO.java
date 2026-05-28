package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.domain.DiffFormBillItem;
import cn.wilmar.acrc.domain.StacFormBillFeeItem;
import cn.wilmar.acrc.domain.dto.BillDiscountApplyFormInfoDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: ReimburseDataVO
 * @Description: 报销数据VO
 * @Author: yangmingrui
 * @CreateAt: 2025-08-28 16:18
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-08-28 16:18
 * @Comments: 报销数据VO
 * @version: V1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("报销数据VO")
public class ReimburseDataVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("需要报销的票折行项目信息")
    private List<DiffFormBillItem> billItems;

    @ApiModelProperty("勾选的活动单信息")
    private List<BillDiscountApplyFormInfoDto> actData;
    
    @ApiModelProperty("需要报销的账扣费用行项目数据")
    private List<StacFormBillFeeItem> stacBillFeeItems;
}
