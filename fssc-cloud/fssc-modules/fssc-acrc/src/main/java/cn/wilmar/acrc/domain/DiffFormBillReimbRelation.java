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
 * 票折费用与报销单关联关系表
 *
 * @TableName diff_form_bill_reimb_relation
 */
@TableName(value = "diff_form_bill_reimb_relation")
@Data
@ApiModel(value = "票折费用与报销单关联关系表")
public class DiffFormBillReimbRelation extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 票折流程单据号
     */
    @ApiModelProperty(value = "票折流程单据号")
    private String billBusinessId;
    /**
     * 票折费用行项目号
     */
    @ApiModelProperty(value = "票折费用行项目号")
    private Long billItemId;
    /**
     * EPM2.0的报销单号
     */
    @ApiModelProperty(value = "EPM2.0的报销单号")
    private String reimbBusinessId;
    /**
     * EPM2.0的报销单流程类型
     */
    @ApiModelProperty(value = "EPM2.0的报销单流程类型")
    private String reimbProcType;
    /**
     * 删除标记(0-正常，1-删除)
     */
    @ApiModelProperty(value = "删除标记(0-正常，1-删除)")
    private int deleteFlag;

    @ApiModelProperty(value = "流程状态")
    private String procStatus;

    @ApiModelProperty(value = "活动单号")
    private String actApplyNo;

    @ApiModelProperty("拆分原始行")
    @TableField(exist = false)
    private BigDecimal splitOriginalIndex;

    @ApiModelProperty(value = "凭证编号")
    private String belnr;

    @ApiModelProperty(value = "凭证财年")
    private String gjahr;

    @ApiModelProperty(value = "凭证行项目")
    private String buzei;

    @ApiModelProperty(value = "报销金额")
    private BigDecimal reimbAmount;

    @ApiModelProperty(value = "关联类型(0-系统,1-手动)")
    private Integer relateType = 0;

    @ApiModelProperty(value = "关联类型描述(系统/手动)")
    public String getRelateTypeTxt() {
        if (relateType == null) {
            return null;
        }
        return relateType == 1 ? "手工关联" : "系统触发";
    }

    @ApiModelProperty(value = "付款方式编码")
    private String paymentMethod;

    @ApiModelProperty(value = "付款方式描述")
    private String paymentMethodTxt;
}
