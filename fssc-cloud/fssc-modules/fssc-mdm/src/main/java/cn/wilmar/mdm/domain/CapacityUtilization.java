package cn.wilmar.mdm.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 产能利用率-企业上传
 *
 * @TableName prft_capacity_util_upload
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "产能利用率-企业上传")
@TableName(value = "prft_capacity_util_upload")
@Data
public class CapacityUtilization extends BaseEntity implements Serializable {

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("公司代码")
    private String companyCode;

    @ApiModelProperty("产线类别（L4）")
    private String lineCategory;

    @ApiModelProperty("产线类别英文词根（字典键值，不体现在上传模板）")
    private String lineCategoryCode;

    @ApiModelProperty("年度期间")
    private String yearPeriod;

    @ApiModelProperty("年度目标")
    private BigDecimal yearTarget;

    @ApiModelProperty("当年YTD")
    private BigDecimal ytdCurrent;

    @ApiModelProperty("上年YTD")
    private BigDecimal ytdLastYear;
}
