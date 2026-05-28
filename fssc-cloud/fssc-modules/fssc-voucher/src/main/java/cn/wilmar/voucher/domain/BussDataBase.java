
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
import java.util.Map;

/**
 * 业务数据基本信息
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("buss_data_base")
@ApiModel(value = "业务数据基本信息")
public class BussDataBase extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 单据号
     */
    @ApiModelProperty(value = "单据号")
    @TableField("business_id")
    private String businessId;

    /**
     * 凭证类型(0-应付、1-实付、2-暂估)
     */
    @ApiModelProperty(value = "凭证类型(0-应付、1-实付、2-暂估)")
    @TableField("voucher_type")
    private String voucherType;

    /**
     * 单据类型
     */
    @ApiModelProperty(value = "单据类型")
    @TableField("form_code")
    private String formCode;

    /**
     * 系统来源
     */
    @ApiModelProperty(value = "系统来源")
    @TableField("source_sys")
    private String sourceSys;

    /**
     * 核算系统(SAP-SAP,金蝶-KINGDEE,用友-UFIDA)
     */
    @ApiModelProperty(value = "核算系统(SAP-SAP,金蝶-KINGDEE,用友-UFIDA)")
    @TableField("accounting_sys")
    private String accountingSys;

    /**
     * 业务数据详情
     */
    @ApiModelProperty(value = "业务数据详情")
    @TableField(exist = false)
    private BussDataDetail bussDataDetail;

    /**
     * 业务数据详情
     */
    @ApiModelProperty(value = "业务数据详情")
    @TableField(exist = false)
    private Map<String, Object> detail;


    /**
     * 单据范围
     */
    @ApiModelProperty(value = "单据范围")
    @TableField(exist = false)
    private String flowScope;

    /**
     * 制单人
     */
    @ApiModelProperty(value = "制单人")
    @TableField(exist = false)
    private String creator;

    /**
     * 单据名称
     */
    @ApiModelProperty(value = "单据名称")
    @TableField(exist = false)
    private String businessName;

    /**
     * 单据申请日期
     */
    @ApiModelProperty(value = "单据申请日期")
    @TableField(exist = false)
    private String businessApplicationDate;

    /**
     * 业务系统唯一标识
     */
    @ApiModelProperty(value = "业务系统唯一标识")
    private String uuid;

    /**
     * 生成凭证后立即推送SAP
     */
    @ApiModelProperty(value = "生成凭证后立即推送SAP")
    @TableField(exist = false)
    private boolean pushSapAfterGen;
}