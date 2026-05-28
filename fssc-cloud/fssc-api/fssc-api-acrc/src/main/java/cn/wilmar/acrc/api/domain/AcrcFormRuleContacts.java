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

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc
 * @Package: cn.wilmar.acrc.domain
 * @Description: 智能对账系统配置联系人信息
 * @Author: guofeng5
 * @CreateAt: 2023-12-27 17:18
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2023-12-27 17:18
 * @Comments: 智能对账系统配置联系人信息
 * @version: V1.0
 */
@TableName(value ="acrc_form_rule_contacts")
@Data
@NoArgsConstructor
@ApiModel(value = "AcrcFormRuleContacts", description = "智能对账系统配置联系人信息")
public class AcrcFormRuleContacts extends BaseEntity implements Serializable {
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
     * 联系人类型，1业务员，2税票接收人，询征人
     */
    @ApiModelProperty(value = "联系人类型", notes = "联系人类型，1业务员，2税票接收人，询征人", required = true)
    @NotNull(message = "{contactsType}{canNotEmpty}")
    private Integer contactsType;

    /**
     * 业务员员工编号
     */
    @ApiModelProperty(value = "业务员域账号", notes = "业务员域账号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String contactsEmpId;

    /**
     * 联系人名称
     */
    @ApiModelProperty(value = "联系人名称", notes = "联系人名称", required = true)
    @NotBlank(message = "{contactsName}{canNotEmpty}")
    private String contactsName;

    /**
     * 联系人电话
     */
    @ApiModelProperty(value = "联系人电话", notes = "联系人电话", required = true)
    @Pattern(regexp = "$|^1[3-9]\\d{9}$", message = "{contactsPhone}{incorrectFormat}")
    private String contactsPhone;

    /**
     * 联系人邮箱
     */
    @ApiModelProperty(value = "联系人邮箱", notes = "联系人邮箱")
    @Email(message = "{contactsEmail}{incorrectFormat}")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String contactsEmail;

    /**
     * 是否税票接收人，1为是，0为否
     */
    @ApiModelProperty(value = "是否税票接收人", notes = "是否税票接收人1为是，0为否")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer isTax;

    /**
     * 是否询征人，1为是，0为否
     */
    @ApiModelProperty(value = "是否询征人", notes = "是否询征人1为是，0为否")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer isInquirer;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}