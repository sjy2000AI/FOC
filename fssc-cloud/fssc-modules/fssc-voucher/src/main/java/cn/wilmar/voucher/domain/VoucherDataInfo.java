package cn.wilmar.voucher.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 凭证数据信息
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "凭证数据信息")
@TableName(value = "voucher_data_info")
@Data
public class VoucherDataInfo extends BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Excel(name = "序号", sort = 1)
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 凭证编码
     */
    @Excel(name = "凭证号", sort = 5)
    @ApiModelProperty(value = "凭证编码")
    private String voucherCode;

    /**
     * 凭证名称
     */
    @Excel(name = "凭证名称", sort = 4)
    @ApiModelProperty(value = "凭证名称")
    private String voucherName;

    /**
     * 凭证类型(0-应付、1-实付、2-暂估)
     */
    @Excel(name = "凭证类型", readConverterExp = "0=应付凭证,2=实付凭证,3=暂估凭证,5=认证凭证,6=总账凭证", sort = 6)
    @ApiModelProperty(value = "凭证类型(0-应付凭证、2-实付凭证、3-暂估凭证、5-认证凭证、6-总账凭证)")
    private String voucherType;

    /**
     * 凭证状态
     */
    @Excel(name = "凭证状态", readConverterExp = "GEN_FAIL=生成失败,NON_PUSH=已生成未推送,PUSHING=推送中,ACCOUNTING=已推送记账中,ACCOUNT_SUCCESS=已推送记账成功,ACCOUNT_FAIL=已推送记账失败,PUSH_FAIL=推送失败", sort = 7)
    @ApiModelProperty(value = "凭证状态")
    private String voucherStatus;

    /**
     * 失败原因
     */
    //@Excel(name = "失败原因", sort = 5)
    @ApiModelProperty(value = "失败原因")
    private String errMsg;

    /**
     * 核算凭证号
     */
    //@Excel(name = "核算凭证号", sort = 6)
    @ApiModelProperty(value = "核算凭证号")
    private String accountingVoucherNo;

    /**
     * 制单人
     */
    @Excel(name = "制证人", sort = 8)
    @ApiModelProperty(value = "制单人")
    private String creator;

    /**
     * 记账日期
     */
    @Excel(name = "记账日期", sort = 9)
    @ApiModelProperty(value = "记账日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date accountingDate;

    /**
     * 核算系统(SAP-SAP,金蝶-KINGDEE,用友-UFIDA)
     */
    @Excel(name = "核算系统", readConverterExp = "SAP=SAP,KINGDEE=金蝶,UFIDA=用友", sort = 10)
    @ApiModelProperty(value = "核算系统(SAP-SAP,金蝶-KINGDEE,用友-UFIDA)")
    private String accountingSys;

    /**
     * 凭证信息JSON
     */
    @ApiModelProperty(value = "凭证信息JSON")
    private String voucherContent;

    /**
     * 单据编号
     */
    @Excel(name = "单据编号", sort = 3)
    @ApiModelProperty(value = "单据编号")
    private String businessId;

    /**
     * 单据名称
     */
    @Excel(name = "单据名称", sort = 2)
    @ApiModelProperty(value = "单据名称")
    private String businessName;

    /**
     * 单据申请日期
     */
    @Excel(name = "单据申请日期", sort = 11)
    @ApiModelProperty(value = "单据申请日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date businessApplicationDate;

    /**
     * 模板ID
     */
    @ApiModelProperty(value = "模板ID")
    private Long templateId;

    /**
     * 模板内容
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "模板内容")
    private VoucherTemplateContent voucherTemplateContent;

    /**
     * 凭证数据信息修改日志
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "凭证数据信息修改日志")
    private List<VoucherDataInfoModifyLog> voucherDataInfoModifyLogList;

    /**
     * 单据申请日期开始时间
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "单据申请日期开始时间")
    private Date businessApplicationDateStart;

    /**
     * 单据申请日期截止时间
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "单据申请日期截止时间")
    private Date businessApplicationDateEnd;

    /**
     * 记账日期开始时间
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "记账日期开始时间")
    private Date accountingDateStart;

    /**
     * 记账日期截止时间
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "记账日期截止时间")
    private Date accountingDateEnd;

    /**
     * id列表
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "id列表")
    private List<Long> ids;

    /**
     * 业务系统唯一标识
     */
    @ApiModelProperty(value = "业务系统唯一标识")
    private String uuid;

    /**
     * 公司代码
     */
    @ApiModelProperty(value = "公司代码")
    private String companyCode;

    /**
     * 凭证年度
     */
    @ApiModelProperty(value = "凭证年度")
    private String voucherYear;
}
