package cn.wilmar.acrc.domain.dto;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: CfgMrtlMapExcelDTO
 * @Description: 物料映射导出ExcelDTO
 * @Author: yangmingrui
 * @CreateAt: 2025-06-26 15:57
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-06-26 15:57
 * @Comments: 物料映射导出ExcelDTO
 * @version: V1.0
 */
@ApiModel(value = "DiffCfgMrtlMap", description = "物料映射导出ExcelDTO")
@Data
@ExcelIgnoreUnannotated
public class CfgMrtlMapExcelDTO implements Serializable  {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "销售组织")
    @ExcelProperty(value = "*销售组织")
    private String vkorg;

    @ApiModelProperty(value = "销售组织描述")
    private String vtext;

    @ApiModelProperty(value = "事业部")
    @ExcelProperty(value = "*事业部")
    private String bu;

    @ApiModelProperty(value = "事业部描述")
    private String buTxt;

    @ApiModelProperty(value = "客户")
    @ExcelProperty(value = "*客户")
    private String kunnr;

    @ApiModelProperty(value = "客户名称")
    private String ktext;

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

    @ApiModelProperty(value = "品牌描述")
    @ExcelProperty(value = "品牌")
    private String brandTxt;

    @ApiModelProperty(value = "物料中类代码")
    private String midClss;

    @ApiModelProperty(value = "物料中类描述")
    @ExcelProperty(value = "物料中类")
    private String midClssTxt;

    @ApiModelProperty(value = "物料小小类编码")
    private String xxlei2;

    @ApiModelProperty(value = "物料小小类描述")
    @ExcelProperty(value = "物料小小类")
    private String xxtxt2;

    @ApiModelProperty(value = "删除标识", notes = "(0:正常1:删除)")
    private Integer statusFlag;

    @ApiModelProperty(value = "删除标识描述")
    @ExcelProperty(value = "数据状态")
    private String statusFlagTxt;

    @ApiModelProperty(value = "创建时间")
    @ExcelProperty("创建时间")
    private Date createTime;

    @ApiModelProperty(value = "创建人")
    @ExcelProperty("创建人")
    private String createBy;

    @ApiModelProperty(value = "创建单号")
    @ExcelProperty(value = "创建单号")
    private String businessId;

    @ApiModelProperty(value = "更新时间")
    @ExcelProperty("更新时间")
    private Date updateTime;

    @ApiModelProperty(value = "更新人")
    @ExcelProperty("更新人")
    private String updateBy;

    @ApiModelProperty(value = "转换系数")
    private BigDecimal coefficient;

}
