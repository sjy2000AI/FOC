package cn.wilmar.acrc.api.domain;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: Test
 * @Description: 智能对账系统配置账单时间、推送时间信息
 * @Author: guofeng5
 * @CreateAt: 2023-12-27 17:18
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2023-12-27 17:18
 * @Comments: 智能对账系统配置账单时间推送时间信息
 * @version: V1.0
 */
@TableName(value = "acrc_form_rule_time")
@Data
@NoArgsConstructor
@ApiModel(value = "AcrcFormRuleTime", description = "智能对账系统配置账单时间推送时间交票时间信息")
public class AcrcFormRuleTime extends BaseEntity implements Serializable {
    /**
     * 主键
     */
    @ApiModelProperty(value = "主键", notes = "主键")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 单据号
     */
    @ApiModelProperty(value = "单据号", notes = "单据号")
    private String businessId;

    /**
     * 类型：0账单时间、1推送时间
     */
    @ApiModelProperty(value = "类型", notes = "类型：0账单时间、1推送时间", required = true)
    @NotBlank(message = "{category}{canNotEmpty}")
    private Integer category;

    /**
     * 周，多天用逗号分隔
     */
    @ApiModelProperty(value = "周", notes = "周，多天用逗号分隔")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String weeks;

    /**
     * 日，多天用逗号分隔
     */
    @ApiModelProperty(value = "日", notes = "日，多天用逗号分隔")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String days;

    /**
     * 时间，不同时间用逗号分隔
     */
    @ApiModelProperty(value = "时间", notes = "时间，不同时间用逗号分隔")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String times;

    // 增加交票时间 USER STORY 137645 TASK 138420
    // @ApiModelProperty(value = "实时|不固定", notes = "账单时间和交票时间")
    // private boolean anytime;

    // #6597 #7174 增加时间类型：非周日时间的，anytime-实时或不固定；ondemand-按需
    @ApiModelProperty(value = "按需", notes = "只有对账类型=直挂直对，才可以选择按需")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String timeType;
    
    /**
     * 状态
     */
    @ApiModelProperty(value = "状态", notes = "状态")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String ruleStatus;

    @TableField(updateStrategy = FieldStrategy.IGNORED)
    @ApiModelProperty(value = "结算区间", notes = "结算区间")
    private String settlementPeriod;

    //结算区间list，前端传值使用
    @TableField(exist = false)
    private List<String> settlementPeriodList;

    /**
     * 双周，多天用逗号分隔
     */
    @ApiModelProperty(value = "双周", notes = "双周，多天用逗号分隔")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String evenWeeks;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}