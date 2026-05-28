package cn.wilmar.acrc.domain.dto;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: CfgMrtlMapTemplateDTO
 * @Description: 物料映射上传数据DTO
 * @Author: yangmingrui
 * @CreateAt: 2025-06-29 20:57
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-06-29 20:57
 * @Comments: 物料映射上传数据DTO
 * @version: V1.0
 */
@Data
@NoArgsConstructor
@ExcelIgnoreUnannotated
public class CfgMrtlMapTemplateDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "销售组织")
    @ExcelProperty(value = "*销售组织")
    private String vkorg;

    @ApiModelProperty(value = "事业部")
    @ExcelProperty(value = "*事业部")
    private String bu;

    @ApiModelProperty(value = "客户")
    @ExcelProperty(value = "*客户")
    private String kunnr;

    @ApiModelProperty(value = "组编码")
    @ExcelProperty(value = "*分组号")
    private Integer groupId;

    @ApiModelProperty(value = "组行项目号")
    @ExcelProperty(value = "*序号")
    private Integer groupItem;

    @ApiModelProperty(value = "物料号")
    @ExcelProperty(value = "*物料号")
    private String mrtl;

    @ApiModelProperty(value = "物料名称")
    @ExcelProperty(value = "物料描述")
    private String mrtlTxt;

    @ApiModelProperty(value = "品牌")
    private String brand;

    @ApiModelProperty(value = "物料中类代码")
    private String midClss;

    @ApiModelProperty(value = "物料小小类编码")
    private String xxlei2;

    @ApiModelProperty(value = "删除标识", notes = "(0:正常1:删除)")
    private Integer statusFlag;

    @ApiModelProperty(value = "创建单号")
    @ExcelProperty(value = "创建单号")
    private String businessId;

}
