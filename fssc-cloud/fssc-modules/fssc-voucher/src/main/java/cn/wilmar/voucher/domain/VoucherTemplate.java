package cn.wilmar.voucher.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * 凭证模板表
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "凭证模板")
@TableName(value = "voucher_template")
@Data
public class VoucherTemplate extends BaseEntity implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 模板名称
     */
    @ApiModelProperty(value = "模板名称")
    private String templateName;

    /**
     * 模板描述
     */
    @ApiModelProperty(value = "模板描述")
    private String templateDesc;

    /**
     * 核算系统(SAP-SAP,金蝶-KINGDEE,用友-UFIDA)
     */
    @ApiModelProperty(value = "核算系统(SAP-SAP,金蝶-KINGDEE,用友-UFIDA)")
    private String accountingSys;

    /**
     * 凭证类型(0-应付、1-实付、2-暂估)
     */
    @ApiModelProperty(value = "凭证类型(0-应付、1-实付、2-暂估)")
    private String voucherType;

    /**
     * 单据范围(多选)
     */
    @ApiModelProperty(value = "单据范围(多选)")
    private String flowScope;

    /**
     * 模板状态(0-草稿,1-发布)
     */
    @ApiModelProperty(value = "模板状态(0-草稿,1-发布)")
    private Integer templateStatus;

    /**
     * 状态(启用-0,禁用-1)
     */
    @ApiModelProperty(value = "状态(启用-0,禁用-1)")
    private Integer enabled;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * 凭证模板公司范围列表
     */
    @TableField(exist = false)
    private List<VoucherTemplateUseScope> voucherTemplateUseScopeList;

    /**
     * 单据范围列表
     */
    @TableField(exist = false)
    private List<String> flowScopeList;

    /**
     * 公司范围列表
     */
    @TableField(exist = false)
    private List<String> companyCodeList;
}
