package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.domain.CfgLoanBusinessReason;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * @Description: 业务原因前端查询入参类
 * @Author: xinpu
 * @Date: 2024-03-18 15:26
 * @Version: v1.0
 **/
@ApiModel(value = "LoanBusinessReasonVo", description = "业务原因前端查询入参类")
@Data
public class LoanBusinessReasonVo {
    @ApiModelProperty(value = "业务查询条件清单")
    private CfgLoanBusinessReason queryFilter;
    @ApiModelProperty(value = "前端过滤条件清单")
    private Map<String, MultiVauleFilterVo> filter;
}