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

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 客户数据—结算单数据
 *
 * @author yangmingrui
 * @TableName acrc_form_settlement_data
 */
@TableName(value = "acrc_form_settlement_data")
@ApiModel(value = "客户对账数据-收退货结算单", description = "收退货结算单信息")
@Data
public class AcrcFormSettlementData extends BaseEntity implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id",  hidden = true)
    private Long id;

    /**
     * 集团/系统
     */
    @JsonProperty("GROUP")
    @Alias("GROUP")
    @ApiModelProperty(value = "集团/系统", notes = "请填写")
    private String grp;

    /**
     * 公司代码
     */
    @JsonProperty("GSDM")
    @Alias("GSDM")
    @NotBlank(message = "销售组织代码为空")
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "销售组织代码只能包含字母和数字")
    @Length(min = 1, max = 4, message = "销售组织代码长度最大为4")
    @ApiModelProperty(value = "销售组织代码", required = true)
    private String gsdm;

    /**
     * 公司名称
     */
    @JsonProperty("GSMC")
    @Alias("GSMC")
    @ApiModelProperty(value = "销售组织名称")
    private String gsmc;

    /**
     * 单据编号/结算单号
     */
    @JsonProperty("DJBH")
    @Alias("DJBH")
    @ApiModelProperty(value = "单据编号/结算单号")
    private String djbh;

    /**
     * 结算单含税金额
     */
    @JsonProperty("HSJE")
    @Alias("HSJE")
    @ApiModelProperty(value = "结算单含税金额")
    private BigDecimal hsje;

    /**
     * 门店（卖场）
     */
    @JsonProperty("MDMC")
    @Alias("MDMC")
    @ApiModelProperty(value = "门店（卖场）")
    private String mdmc;

    /**
     * 售达方（sap)
     */
    @JsonProperty("SUDF")
    @Alias("SUDF")
    @NotBlank(message = "售达方代码为空")
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "售达方代码不能包含中文或特殊符号")
    @Length(min = 1, max = 10, message = "售达方代码长度最大为10")
    @ApiModelProperty(value = "售达方（SAP)", required = true)
    private String sudf;

    /**
     * 送达方（sap)
     */
    @JsonProperty("SODF")
    @Alias("SODF")
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "送达方代码不能包含中文或特殊符号")
    @Length(min = 1, max = 10, message = "送达方代码长度最大为10")
    @ApiModelProperty(value = "送达方（SAP)")
    private String sodf;

    /**
     * 收退类型
     */
    @JsonProperty("STLX")
    @Alias("STLX")
    @ApiModelProperty(value = "收退类型")
    private String stlx;

    /**
     * 收退货日期
     */
    @JsonProperty("STRQ")
    @Alias("STRQ")
    @ApiModelProperty(value = "收退货日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date strq;

    /**
     * 采购订单号
     */
    @JsonProperty("CGDDH")
    @Alias("CGDDH")
    @ApiModelProperty(value = "采购订单号")
    private String cgddh;

    /**
     * 收货号
     */
    @JsonProperty("SHH")
    @Alias("SHH")
    @ApiModelProperty(value = "收货号")
    private String shh;

    /**
     * 商品编号
     */
    @JsonProperty("SPBM")
    @Alias("SPBM")
    @ApiModelProperty(value = "商品编号")
    private String spbm;

    /**
     * 商品描述
     */
    @JsonProperty("SPMS")
    @Alias("SPMS")
    @ApiModelProperty(value = "商品描述")
    private String spms;

    /**
     * 物料号
     */
    @JsonProperty("WLH")
    @Alias("WLH")
    @ApiModelProperty(value = "物料号")
    private String wlh;

    /**
     * 物料描述
     */
    @JsonProperty("WLMS")
    @Alias("WLMS")
    @ApiModelProperty(value = "物料描述")
    private String wlms;

    /**
     * 数量（卖场）
     */
    @JsonProperty("MCSL")
    @Alias("MCSL")
    @ApiModelProperty(value = "数量（卖场）")
    private BigDecimal mcsl;

    /**
     * 数量（计算箱数）
     */
    @JsonProperty("JSXS")
    @Alias("JSXS")
    @ApiModelProperty(value = "数量（计算箱数）")
    private BigDecimal jsxs;

    /**
     * 单价（卖场）
     */
    @JsonProperty("MCDJ")
    @Alias("MCDJ")
    @ApiModelProperty(value = "单价（卖场）")
    private String mcdj;

    /**
     * 计算箱价
     */
    @JsonProperty("JSXJ")
    @Alias("JSXJ")
    @ApiModelProperty(value = "计算箱价")
    private BigDecimal jsxj;

    /**
     * 税率
     */
    @JsonProperty("SL")
    @Alias("SL")
    @ApiModelProperty(value = "税率")
    private String sl;

    /**
     * 扣点
     */
    @JsonProperty("KD")
    @Alias("KD")
    @ApiModelProperty(value = "扣点")
    private String kd;

    /**
     * 未税未含扣点金额
     */
    @JsonProperty("ZQWS")
    @Alias("ZQWS")
    @ApiModelProperty(value = "未税未含扣点金额(折前未税金额)")
    private BigDecimal zqws;

    /**
     * 未税含扣点金额
     */
    @JsonProperty("ZHWS")
    @Alias("ZHWS")
    @ApiModelProperty(value = "未税含扣点金额(折后未税金额)")
    private BigDecimal zhws;

    /**
     * 含税未扣点
     */
    @JsonProperty("ZQHS")
    @Alias("ZQHS")
    @ApiModelProperty(value = "含税未扣点金额(折前含税金额)")
    private BigDecimal zqhs;

    /**
     * 含税含扣点
     */
    @JsonProperty("ZHHS")
    @Alias("ZHHS")
    @ApiModelProperty(value = "含税含扣点金额(折后含税金额)")
    private BigDecimal zhhs;

    /**
     * 备注
     */
    @JsonProperty("BZ")
    @Alias("BZ")
    @ApiModelProperty(value = "备注")
    private String bz;

    /**
     * sap销售订单号
     */
    @JsonProperty("SAP_SO")
    @Alias("SAP_SO")
    @ApiModelProperty(value = "SAP销售订单号")
    private String sapSo;

    /**
     * sap提单号
     */
    @JsonProperty("SAP_TO")
    @Alias("SAP_TO")
    @ApiModelProperty(value = "SAP提单号")
    private String sapTo;

    /**
     * 抓取账号
     */
    @JsonProperty("ZQZH")
    @Alias("ZQZH")
    @ApiModelProperty(value = "抓取账号")
    private String zqzh;

    /**
     * 更新标记
     */
    @JsonProperty("GXBJ")
    @Alias("GXBJ")
    @ApiModelProperty(value = "更新标记")
    private String gxbj;

    /**
     * uuid
     */
    @JsonProperty("UUID")
    @Alias("UUID")
    @NotBlank(message = "UUID为空")
    @ApiModelProperty(value = "uuid", required = true)
    private String uuid;

    /**
     * 网站删除标记
     */
    @JsonProperty("DELE")
    @Alias("DELE")
    @ApiModelProperty(value = "网站删除标记")
    private String dele;

    /**
     * 是否手工上传
     */
    @JsonProperty("SCBJ")
    @Alias("SCBJ")
    @NotBlank(message = "是否手工上传标记为空")
    @ApiModelProperty(value = "是否手工上传", hidden = true)
    private String scbj;

    /**
     * 传输批次号
     */
    @JsonProperty("CSPCH")
    @Alias("CSPCH")
    @ApiModelProperty(value = "传输批次号", required = true)
    private String cspch;

    /**
     * 上传人id
     */
    @ApiModelProperty(value = "上传人Id", hidden = true)
    private String uploadBy;

    /**
     * 上传人姓名
     */
    @ApiModelProperty(value = "上传人姓名", hidden = true)
    private String uploadByTxt;

    /**
     * 上传时间
     */
    @ApiModelProperty(value = "上传时间", hidden = true)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date uploadTime;

    /**
     * 来源系统
     */
    @JsonProperty("SOURCESYSID")
    @Alias("SOURCESYSID")
    @ApiModelProperty(value = "来源系统", required = true)
    private String sourceSysId;

    /**
     * 原价
     */
    @ApiModelProperty(value = "原价")
    private BigDecimal basePrice;

    /**
     * 计量单位
     */
    @ApiModelProperty(value = "计量单位")
    private String jldw;

    /**
     * 订单类型
     */
    @ApiModelProperty(value = "订单类型")
    private String ddlx;

    /**
     * 收货数量
     */
    @ApiModelProperty(value = "收货数量")
    private BigDecimal shsl;

    /**
     * 是否已对账 1:是 0:否
     */
    @ApiModelProperty(value = "是否已对账 1:是 0:否", hidden = true)
    private Integer isAcct;

    /**
     * 条码号
     */

    @JsonProperty("BARCODE")
    @Alias("BARCODE")
    @ApiModelProperty(value = "条码号")
    private String barCode;

    /**
     * 业态编码
     */
    @ApiModelProperty(value = "业态编码")
    private String operationType;

    @ApiModelProperty(value = "事业部")
    private String bu;

    @ApiModelProperty(value = "对账批次号")
    private String batchNo;

    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人", hidden = true)
    private String createBy;

    /**
     * 创建时间
     */
    @JsonProperty("CREATETIME")
    @Alias("CREATETIME")
    @ApiModelProperty(value = "创建时间", hidden = true)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人
     */
    @ApiModelProperty(value = "更新人", hidden = true)
    private String updateBy;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间", hidden = true)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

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
     * 事业部描述
     */
    @ApiModelProperty(value = "事业部描述")
    @JsonIgnore
    private String buTxt;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}