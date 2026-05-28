package cn.wilmar.acrc.domain;

import cn.hutool.core.annotation.Alias;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 客户数据-折让费用
 *
 * @author yangmingrui
 * @TableName acrc_form_discount_fee
 */
@TableName(value = "acrc_form_discount_fee")
@ApiModel(value = "客户对账数据-折让费用", description = "折让费用信息")
@Data
public class AcrcFormDiscountFee extends BaseEntity implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id", notes = "")
    private Long id;

    /**
     * 集团/系统
     */
    @JsonProperty("GROUP")
    @Alias("GROUP")
    @ApiModelProperty(value = "集团/系统", notes = "")
    private String grp;

    /**
     * 公司代码
     */
    @JsonProperty("GSDM")
    @Alias("GSDM")
    @NotBlank(message = "销售组织代码为空")
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "销售组织代码只能包含字母和数字")
    @Length(min = 1, max = 4, message = "销售组织代码长度最大为4")
    @ApiModelProperty(value = "公司代码", notes = "")
    private String gsdm;

    /**
     * 公司名称
     */
    @JsonProperty("GSMC")
    @Alias("GSMC")
    @ApiModelProperty(value = "公司名称", notes = "")
    private String gsmc;

    /**
     * 门店
     */
    @JsonProperty("MDMC")
    @Alias("MDMC")
    @ApiModelProperty(value = "门店", notes = "")
    private String mdmc;

    /**
     * 售达方（sap)
     */
    @JsonProperty("SUDF")
    @Alias("SUDF")
    @NotBlank(message = "售达方代码为空")
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "售达方代码不能包含中文或特殊符号")
    @Length(min = 1, max = 10, message = "售达方代码长度最大为10")
    @ApiModelProperty(value = "售达方（sap)", notes = "")
    private String sudf;

    /**
     * 送达方(sap)
     */
    @JsonProperty("SODF")
    @Alias("SODF")
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "送达方代码不能包含中文或特殊符号")
    @Length(min = 1, max = 10, message = "送达方代码长度最大为10")
    @ApiModelProperty(value = "送达方(sap)", notes = "")
    private String sodf;

    /**
     * 结算单号
     */
    @JsonProperty("DJBH")
    @Alias("DJBH")
    @ApiModelProperty(value = "结算单号", notes = "")
    private String djbh;

    /**
     * 费用单号
     */
    @JsonProperty("FYDH")
    @Alias("FYDH")
    @ApiModelProperty(value = "费用单号", notes = "")
    private String fydh;

    /**
     * 费用名称
     */
    @JsonProperty("FYMC")
    @Alias("FYMC")
    @ApiModelProperty(value = "费用名称", notes = "")
    private String fymc;

    /**
     * 税率
     */
    @JsonProperty("SL")
    @Alias("SL")
    @ApiModelProperty(value = "税率", notes = "")
    private String sl;

    /**
     * 扣点
     */
    @JsonProperty("KD")
    @Alias("KD")
    @ApiModelProperty(value = "扣点", notes = "")
    private String kd;

    /**
     * 未税未含扣点金额
     */
    @JsonProperty("ZQWS")
    @Alias("ZQWS")
    @Digits(integer = 3, fraction = 2, message = "折前未税金额小数位有效位数不能超过3位")
    @ApiModelProperty(value = "未税未含扣点金额", notes = "")
    private BigDecimal zqws;

    /**
     * 未税含扣点金额
     */
    @JsonProperty("ZHWS")
    @Alias("ZHWS")
    @Digits(integer = 3, fraction = 2, message = "折后未税金额小数位有效位数不能超过3位")
    @ApiModelProperty(value = "未税含扣点金额", notes = "")
    private BigDecimal zhws;

    /**
     * 含税未扣点金额
     */
    @JsonProperty("ZQHS")
    @Alias("ZQHS")
    @Digits(integer = 3, fraction = 2, message = "折前含税金额小数位有效位数不能超过3位")
    @ApiModelProperty(value = "含税未扣点金额", notes = "")
    private BigDecimal zqhs;

    /**
     * 含税含扣点金额
     */
    @JsonProperty("ZHHS")
    @Alias("ZHHS")
    @Digits(integer = 3, fraction = 2, message = "折后含税金额小数位有效位数不能超过3位")
    @ApiModelProperty(value = "含税含扣点金额", notes = "")
    private BigDecimal zhhs;

    /**
     * 抓取账号
     */
    @JsonProperty("ZQZH")
    @Alias("ZQZH")
    @ApiModelProperty(value = "抓取账号", notes = "")
    private String zqzh;

    /**
     * 备注
     */
    @JsonProperty("BZ")
    @Alias("BZ")
    @ApiModelProperty(value = "备注", notes = "")
    private String bz;

    /**
     * 更新标记
     */
    @JsonProperty("GXBJ")
    @Alias("GXBJ")
    @ApiModelProperty(value = "更新标记", notes = "")
    private String gxbj;

    /**
     * uuid
     */
    @JsonProperty("UUID")
    @Alias("UUID")
    @NotBlank(message = "UUID为空")
    @ApiModelProperty(value = "uuid", notes = "")
    private String uuid;

    /**
     * 网站删除标记
     */
    @JsonProperty("DELE")
    @Alias("DELE")
    @ApiModelProperty(value = "网站删除标记", notes = "")
    private String dele;

    /**
     * 是否手工上传
     */
    @JsonProperty("SCBJ")
    @Alias("SCBJ")
    @NotBlank(message = "是否手工上传标记为空")
    @ApiModelProperty(value = "是否手工上传", notes = "")
    private String scbj;

    /**
     * 传输批次号
     */
    @JsonProperty("CSPCH")
    @Alias("CSPCH")
    @ApiModelProperty(value = "传输批次号", notes = "")
    private String cspch;

    /**
     * 上传人id
     */
    @ApiModelProperty(value = "上传人id", notes = "")
    private String uploadBy;

    /**
     * 上传人姓名
     */
    @ApiModelProperty(value = "上传人姓名", notes = "")
    private String uploadByTxt;

    /**
     * 上传时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "上传时间", notes = "")
    private Date uploadTime;

    /**
     * 来源系统
     */
    @JsonProperty("SOURCESYSID")
    @Alias("SOURCESYSID")
    @ApiModelProperty(value = "来源系统", notes = "")
    private String sourceSysId;

    /**
     * 是否已对账 1-是;0-否;
     */
    @ApiModelProperty(value = "是否已对账 1:是0:否", notes = "")
    private Integer isAcct;

    /**
     * 物料编码
     */
    @ApiModelProperty(value = "物料编码", notes = "")
    private String matnr;

    /**
     * 物料名称
     */
    @ApiModelProperty(value = "物料名称", notes = "")
    private String maktx;

    /**
     * 产线
     */
    @ApiModelProperty(value = "产线", notes = "")
    private String productLine;

    /**
     * 对账批次号
     */
    @ApiModelProperty(value = "对账批次号", notes = "")
    private String batchNo;

    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人", notes = "")
    private String createBy;

    /**
     * 创建时间
     */
    @JsonProperty("CREATETIME")
    @Alias("CREATETIME")
    @ApiModelProperty(value = "创建时间", notes = "")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人
     */
    @ApiModelProperty(value = "更新人", notes = "")
    private String updateBy;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间", notes = "")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 单据类型（收退类型）
     */
    @ApiModelProperty(value = "单据类型（收退类型）")
    @JsonIgnore
    private String voucherType;

    /**
     * 系统代码
     */
    @ApiModelProperty(value = "系统代码")
    @JsonIgnore
    private String sysCode;

    /**
     * 系统描述
     */
    @ApiModelProperty(value = "系统描述")
    @JsonIgnore
    private String sysTxt;

    /**
     * 事业部代码
     */
    @ApiModelProperty(value = "事业部代码")
    @JsonIgnore
    private String bu;

    /**
     * 事业部描述
     */
    @ApiModelProperty(value = "事业部描述")
    @JsonIgnore
    private String buTxt;

    @ApiModelProperty("合同费用开始日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date contractStartDate;

    @ApiModelProperty("合同费用截止日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date contractEndDate;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}