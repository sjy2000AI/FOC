package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: MaterialGrossProfitDTO
 * @Description: 物料毛利信息
 * @Author: yangmingrui
 * @CreateAt: 2024-12-23 17:30
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-12-23 17:30
 * @Comments: 物料毛利信息
 * @version: V1.0
 */
@Data
@ApiModel("物料毛利信息DTO")
public class MaterialGrossProfitDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "公司代码")
    private String bukrs;

    @ApiModelProperty(value = "物料代码")
    private String matnr;

    @ApiModelProperty(value = "物料名称")
    private String maktx;

    @ApiModelProperty(value = "可用毛利")
    private BigDecimal grossProfit;

    @ApiModelProperty(value = "产线")
    private String productLine;

    @ApiModelProperty(value = "项目组")
    private String projectGroup;

    @ApiModelProperty(value = "产品管理类型")
    private String pmType;

    @ApiModelProperty(value = "创建时间")
    private Date createAt;

    @ApiModelProperty(value = "创建人")
    private String createBy;

    @ApiModelProperty(value = "创建人姓名")
    private String createByTxt;

    @ApiModelProperty(value = "行项目序号")
    private int itemIndex;

    @ApiModelProperty(value = "已使用金额")
    private BigDecimal usedAmount;

    @ApiModelProperty(value = "剩余可用金额：可用毛利-已使用金额")
    private BigDecimal restAmount;

    @ApiModelProperty(value = "版本号")
    private int vn;
}
