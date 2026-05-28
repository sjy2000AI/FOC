package cn.wilmar.acrc.domain;

import cn.hutool.core.annotation.Alias;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


/**
 * 卖场对账数据—回款账扣
 */
@TableName(value ="stac_form_acct_discount")
@Data
@ApiModel(value = "StacFormAcctDiscount",description = "卖场对账数据—回款账扣")
public class StacFormAcctDiscount implements Serializable {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "主键")
    private Long id;

    @JsonProperty("GROUP")
    @Alias("GROUP")
    @ApiModelProperty(value = "集团/系统")
    private String grp;

    @JsonProperty("GSDM")
    @Alias("GSDM")
    @NotBlank(message = "销售组织代码为空")
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "销售组织代码只能包含字母和数字")
    @Length(min = 1, max = 4, message = "销售组织代码长度最大为4")
    @ApiModelProperty(value = "销售组织代码", required = true)
    private String gsdm;

    @JsonProperty("GSMC")
    @Alias("GSMC")
    @ApiModelProperty(value = "销售组织名称")
    private String gsmc;

    @JsonProperty("MDMC")
    @Alias("MDMC")
    @ApiModelProperty(value = "门店(卖场)")
    private String mdmc;

    @JsonProperty("SUDF")
    @Alias("SUDF")
    @NotBlank(message = "售达方代码为空")
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "售达方代码不能包含中文或特殊符号")
    @Length(min = 1, max = 10, message = "售达方代码长度最大为10")
    @ApiModelProperty(value = "售达方（SAP)", required = true)
    private String sudf;

    @JsonProperty("SODF")
    @Alias("SODF")
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "送达方代码不能包含中文或特殊符号")
    @Length(min = 1, max = 10, message = "送达方代码长度最大为10")
    @ApiModelProperty(value = "送达方")
    private String sodf;

    @JsonProperty("FKRQ")
    @Alias("FKRQ")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "付款日期")
    private Date fkrq;

    @JsonProperty("ZKDH")
    @Alias("ZKDH")
    @ApiModelProperty(value = "账扣单号")
    private String zkdh;

    @JsonProperty("ZKMC")
    @Alias("ZKMC")
    @ApiModelProperty(value = "账扣名称")
    private String zkmc;

    @JsonProperty("HSJE")
    @Alias("HSJE")
    @ApiModelProperty(value = "金额(含税)")
    private BigDecimal hsje;

    @JsonProperty("BZ")
    @Alias("BZ")
    @ApiModelProperty(value = "备注")
    private String bz;

    @JsonProperty("ZQZH")
    @Alias("ZQZH")
    @ApiModelProperty(value = "抓取账号")
    private String zqzh;

    @JsonProperty("DJBH")
    @Alias("DJBH")
    @ApiModelProperty(value = "单据编号")
    private String djbh;

    @JsonProperty("JHFKR")
    @Alias("JHFKR")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "计划付款日")
    private Date jhfkr;

    @JsonProperty("JSDH")
    @Alias("JSDH")
    @ApiModelProperty(value = "结算单号")
    private String jsdh;

    @JsonProperty("FKBH")
    @Alias("FKBH")
    @ApiModelProperty(value = "付款编号")
    private String fkbh;

    @JsonProperty("SAPNO")
    @Alias("SAPNO")
    @ApiModelProperty(value = "sap no")
    private String sapno;


    @JsonProperty("UUID")
    @Alias("UUID")
    @NotBlank(message = "UUID为空")
    @ApiModelProperty(value = "唯一标识(商联推送)")
    private String uuid;

    @ApiModelProperty(value = "sap未清金额，默认为1")
    private BigDecimal sapWrbtrvat;

    @JsonProperty("DELE")
    @Alias("DELE")
    @ApiModelProperty(value = "网站删除标记")
    private String dele;

    @JsonProperty("GXBJ")
    @Alias("GXBJ")
    @ApiModelProperty(value = "更新标记")
    private String gxbj;


    @JsonProperty("SCBJ")
    @Alias("SCBJ")
    @NotBlank(message = "是否手工上传标记为空")
    @ApiModelProperty(value = "上传标记")
    private String scbj;

    @JsonProperty("CSPCH")
    @Alias("CSPCH")
    @ApiModelProperty(value = "传输批次号")
    private String cspch;


    @ApiModelProperty(value = "porta上传标识")
    private String portal;


    @ApiModelProperty(value = "portal标记删除员工号")
    private String delUser;


    @ApiModelProperty(value = "portal标记删除用户名")
    private String delUsernm;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "portal标记删除时间")
    private Date delat;


    @ApiModelProperty(value = "portal删除标识")
    private String delPortal;


    @ApiModelProperty(value = "portal标记删除原因")
    private String delReason;


    @ApiModelProperty(value = "portal上传员工号")
    private String porUser;


    @ApiModelProperty(value = "portal上传用户名")
    private String porUsernm;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "portal上传时间")
    private Date porDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonProperty("CREATETIME")
    @Alias("CREATETIME")
    @ApiModelProperty(value = "创建时间")
    private Date createtime;


    @JsonProperty("SOURCESYSID")
    @Alias("SOURCESYSID")
    @ApiModelProperty(value = "来源系统")
    private String sourceSysId;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}