package cn.wilmar.acrc.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: MaterialGrossProfitFilterVO
 * @Description: 物料毛利查询条件
 * @Author: yangmingrui
 * @CreateAt: 2024-12-23 17:57
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-12-23 17:57
 * @Comments: 物料毛利查询条件VO
 * @version: V1.0
 */
@Data
@ApiModel("物料毛利查询信息VO")
public class MaterialGrossProfitFilterVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "公司代码")
    private String bukrs;

    @ApiModelProperty(value = "物料代码")
    private String matnr;

    @ApiModelProperty(value = "项目组")
    private String projectGrp;

    @ApiModelProperty(value = "产线")
    private String productLine;

    @ApiModelProperty(value = "物料代码清单")
    private List<String> wlList;

}
