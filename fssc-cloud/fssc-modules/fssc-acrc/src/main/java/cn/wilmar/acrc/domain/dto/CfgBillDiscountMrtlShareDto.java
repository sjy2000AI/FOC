package cn.wilmar.acrc.domain.dto;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * @Description: 票折物料分摊配置DTO
 * @Author: xinpu
 * @Date: 2024-12-05 15:08
 * @Version: v1.0
 **/
@Data
public class CfgBillDiscountMrtlShareDto extends BaseEntity {
    @ApiModelProperty(value = "自增主键，新增时null")
    private Long id;

    @ApiModelProperty(value = "配置名称")
    @ExcelProperty(value = "配置名称")
    private String cfgName;

    @ApiModelProperty(value = "配置描述")
    @ExcelProperty(value = "配置描述")
    private String cfgDesc;

    @ApiModelProperty(value = "分摊限制类型")
    private String limitType;

    @ApiModelProperty(value = "分摊限制类型描述")
    private String limitTypeTxt;

    @ApiModelProperty(value = "分摊限制值类型")
    private String limitValueType;

    @ApiModelProperty(value = "分摊限制值类型描述")
    private String limitValueTypeTxt;

    @ApiModelProperty(value = "分摊限制值")
    private BigDecimal limitValue;

    @ApiModelProperty(value = "配置逻辑明细")
    @ExcelProperty(value = "配置逻辑明细")
    private List<CfgBillDiscountMrtlShareLogicDto> logicItems;

    // 获取校验配置内容
    public String getCheckValue() {
        // 分摊限制值保留2位小数
        return String.format("分摊限制类型：%s，分摊限制值类型：%s，分摊限制值：%s,分摊逻辑值：%s",
                limitType,
                limitValueType,
                limitValue != null ? limitValue.setScale(2, RoundingMode.HALF_UP).toPlainString() : "",
                CollUtil.isNotEmpty(logicItems)? logicItems.stream()
                        .map(CfgBillDiscountMrtlShareLogicDto::getCheckValue).toList().toString() : "");
    }

}