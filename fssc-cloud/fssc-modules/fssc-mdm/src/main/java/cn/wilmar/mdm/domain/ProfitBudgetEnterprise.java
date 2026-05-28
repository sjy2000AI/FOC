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
 * 利润预算达成-企业上传（与数据资产_利润预算上传对应）
 *
 * @TableName prft_budget_enterprise_upload
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "利润预算达成-企业上传")
@TableName(value = "prft_budget_enterprise_upload")
@Data
public class ProfitBudgetEnterprise extends BaseEntity implements Serializable {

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

    @ApiModelProperty("年度目标（万元）")
    private BigDecimal profitTarget;

    @ApiModelProperty("当年YTD（万元）")
    private BigDecimal ytdCurrent;

    @ApiModelProperty("上年YTD（万元）")
    private BigDecimal ytdLastYear;

    @ApiModelProperty("其他利润说明")
    private String otherProfitRemark;
}
