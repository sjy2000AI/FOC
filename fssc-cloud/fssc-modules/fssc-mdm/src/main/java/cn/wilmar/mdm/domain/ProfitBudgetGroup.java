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
 * 利润预算达成-集团财务上传
 *
 * @TableName prft_budget_group_upload
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "利润预算达成-集团财务上传")
@TableName(value = "prft_budget_group_upload")
@Data
public class ProfitBudgetGroup extends BaseEntity implements Serializable {

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("公司代码")
    private String companyCode;

    @ApiModelProperty("年度期间")
    private String yearPeriod;

    @ApiModelProperty("集团财务上传当年YTD（万元）")
    private BigDecimal ytdCurrent;

    @ApiModelProperty("集团财务上传上年YTD（万元）")
    private BigDecimal ytdLastYear;
}
