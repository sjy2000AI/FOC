package cn.wilmar.acrc.api.domain;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Project: fssc
 * @Package: cn.wilmar.acrc.domain
 * @Description: 智能对账系统配置清账方式信息
 * @Author: guofeng5
 * @CreateAt: 2023-12-27 17:18
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2023-12-27 17:18
 * @Comments: 智能对账系统配置清账规则信息
 * @version: V1.0
 */
@TableName(value ="acrc_form_rule_ca")
@Data
@NoArgsConstructor
@ApiModel(value = "AcrcFormRuleCa", description = "智能对账系统配置清账规则信息")
public class AcrcFormRuleCa extends BaseEntity implements Serializable {
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "主键", notes = "主键")
    private Long id;

    /**
     * 单据号
     */
    @ApiModelProperty(value = "单据号", notes = "单据号")
    private String businessId;

    /**
     * 信贷范围
     */
    @ApiModelProperty(value = "信贷范围不能为空", notes = "信贷范围不能为空", required = true)
    @NotBlank(message = "{kkber}{canNotEmpty}")
    private String kkber;

    /**
     * 信贷范围描述
     */
    @ApiModelProperty(value = "信贷范围描述", notes ="信贷范围描述")
    private String kkberTxt;

    /**
     * 账期控制类型
     */
    @ApiModelProperty(value = "账期控制类型", required = true)
    @NotBlank(message = "{kunnrAttr}{canNotEmpty}")
    private String avCredit;

    @ApiModelProperty(value = "账期控制类型描述", required = true)
    @TableField(exist = false)
    private String avCreditTxt;
    /**
     * 账期控制类型
     */
    @ApiModelProperty(value = "客户清账属性", required = true)
    private String kunnrAttr;

    /**
     * 账期控制类型描述
     */
    @ApiModelProperty(value = "客户清账属性描述")
    private String kunnrAttrTxt;

    /**
     * 回款明细信息来源
     */
    @ApiModelProperty(value = "回款明细信息来源", notes = "回款明细信息来源", required = true)
    @NotBlank(message = "{inforSources}{canNotEmpty}")
    private String inforSources;

    /**
     * 1任务，2通知，3否
     */
    @ApiModelProperty(value = "是否触发回款流程", notes = "是否触发回款流程")
    @JsonSerialize(using = ToStringSerializer.class)
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String triggerProcess;

    /**
     * 清账方式
     */
    @ApiModelProperty(value = "清账方式", notes = "清账方式", required = true)
    @NotBlank(message = "{cam}{canNotEmpty}")
    private String cam;

    /**
     * 附件编号
     */
    @ApiModelProperty(value = "附件编号", notes = "附件编号")
    @Length(max = 500, message = "{attachmentId}{Length30}")
    private String camAttachmentId;

    /**
     * 附件数量
     */
    @ApiModelProperty(value = "附件数量", notes = "附件数量")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer camAttachmentNum;

    @ApiModelProperty(value = "等待时长", notes = "录款后等待匹配时长(小时),支持两位小数")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal stacWaitTime;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}