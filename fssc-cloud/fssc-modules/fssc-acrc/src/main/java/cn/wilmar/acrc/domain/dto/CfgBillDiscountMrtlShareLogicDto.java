package cn.wilmar.acrc.domain.dto;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Description: 票折物料分摊配置逻辑DTO
 * @Author: xinpu
 * @Date: 2024-12-05 15:08
 * @Version: v1.0
 **/
@Data
public class CfgBillDiscountMrtlShareLogicDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "配置id")
    private Long headId;

    @ApiModelProperty(value = "配置类型")
    @ExcelProperty(value = "配置类型")
    private String cfgType;

    @ApiModelProperty(value = "配置类型描述")
    @ExcelProperty(value = "配置类型描述")
    private String cfgTypeTxt;

    @ApiModelProperty(value = "配置维度清单")
    @ExcelProperty(value = "配置维度清单")
    private List<DicDataDto> cfgDimensionList;

    // 获取检查值
    public String getCheckValue() {
        return String.join(AcrcRuleConstant.DELIMITER,
                this.cfgType,
                CollUtil.isNotEmpty(this.cfgDimensionList)? this.cfgDimensionList.stream()
                        .map(DicDataDto::getValue).toList().toString(): "");
    }
}

