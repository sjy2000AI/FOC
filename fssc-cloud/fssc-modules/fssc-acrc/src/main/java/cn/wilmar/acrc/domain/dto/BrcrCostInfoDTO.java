package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.api.domain.Fssc2ReturnMessage;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: BrcrCostInfoDTO
 * @Description: 借贷项-费用明细清单
 * @Author: yangmingrui
 * @CreateAt: 2025-12-27 14:17
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-12-27 14:17
 * @Comments: 借贷项-费用明细清单
 * @version: V1.0
 */
@Data
@ApiModel(value = "借贷项-费用明细清单", description = "报销单查询的AR借贷项信息")
public class BrcrCostInfoDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "返回结果")
    private Fssc2ReturnMessage msg;

    @ApiModelProperty(value = "AR借贷项信息")
    private List<BrcrCostDetailDTO> infoList;
}
