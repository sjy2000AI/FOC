package cn.wilmar.diff.api.domain;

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

    @ApiModelProperty(value = "事业部")
    private String bu;

    @ApiModelProperty(value = "客户")
    private String kunnr;

    @ApiModelProperty(value = "物料号")
    private String mrtl;

    @ApiModelProperty(value = "物料名称")
    private String mrtlTxt;

    @ApiModelProperty(value = "转换系数")
    private BigDecimal coefficient;
}