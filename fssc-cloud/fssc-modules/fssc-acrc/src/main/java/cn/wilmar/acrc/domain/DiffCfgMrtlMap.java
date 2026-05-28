package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 无法匹配流程-物料映射表
 * @Author: xinpu
 * @Date: 2024-01-03 16:25
 * @Version: v1.0
 **/
@ApiModel(value = "DiffCfgMrtlMap", description = "无法匹配流程-物料映射表")
@TableName(value = "diff_cfg_mrtl_map")
@Data
public class DiffCfgMrtlMap extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "序号", notes = "数据库主键")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "组编码")
    private Integer groupId;

    @ApiModelProperty(value = "组行项目号")
    private Integer groupItem;

    @ApiModelProperty(value = "销售组织")
    private String vkorg;

    @ApiModelProperty(value = "销售组织描述")
    @TableField(exist = false)
    private String vtext;

    @ApiModelProperty(value = "事业部")
    private String bu;

    @ApiModelProperty(value = "事业部描述")
    @TableField(exist = false)
    private String buTxt;

    @ApiModelProperty(value = "客户")
    private String kunnr;

    @ApiModelProperty(value = "客户名称")
    @TableField(exist = false)
    private String ktext;

    @ApiModelProperty(value = "物料号")
    private String mrtl;

    @ApiModelProperty(value = "物料名称")
    private String mrtlTxt;

    @ApiModelProperty(value = "物料小小类编码")
    private String xxlei2;

    @ApiModelProperty(value = "物料小小类描述")
    private String xxtxt2;

    @ApiModelProperty(value = "转换系数")
    private BigDecimal coefficient;

    @ApiModelProperty(value = "物料中类代码")
    private String midClss;

    @ApiModelProperty(value = "物料中类描述")
    @TableField(exist = false)
    private String midClssTxt;

    @ApiModelProperty(value = "品牌")
    private String brand;

    @ApiModelProperty(value = "品牌描述")
    @TableField(exist = false)
    private String brandTxt;

    @ApiModelProperty(value = "删除标识", notes = "(0:正常1:删除)")
    private Integer statusFlag;

    @ApiModelProperty(value = "删除标识描述")
    @TableField(exist = false)
    private String statusFlagTxt;

    @ApiModelProperty(value = "创建单号")
    private String businessId;

}