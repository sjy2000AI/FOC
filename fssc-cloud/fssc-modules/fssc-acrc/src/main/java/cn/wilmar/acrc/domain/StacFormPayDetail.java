package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 单据的付款明细信息
 */
@ApiModel(value = "StacFormPayDetail",description = "单据的付款明细信息")
@TableName(value ="stac_form_pay_detail")
@Data
public class StacFormPayDetail extends BaseEntity implements Serializable {
    @ApiModelProperty(value = "主键")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Excel(name = "单据号", cellType = Excel.ColumnType.STRING, prompt = "单据号")
    @ApiModelProperty(value = "单据号",notes = "单据号")
    private String businessId ;

    @Excel(name = "行项目号", cellType = Excel.ColumnType.NUMERIC, prompt = "行项目号")
    @ApiModelProperty(value = "行项目号",notes = "行项目号")
    private Integer payId ;

    @Excel(name = "公司代码", cellType = Excel.ColumnType.STRING, prompt = "公司代码")
    @ApiModelProperty(value = "公司代码",notes = "公司代码")
    private String bukrs ;
    @Excel(name = "销售组织", cellType = Excel.ColumnType.STRING, prompt = "销售组织")
    @ApiModelProperty(value = "销售组织",notes = "销售组织")
    private String vkorg ;
    @Excel(name = "客户", cellType = Excel.ColumnType.STRING, prompt = "客户")
    @ApiModelProperty(value = "客户",notes = "客户")
    private String kunnr ;
    @Excel(name = "事业部", cellType = Excel.ColumnType.STRING, prompt = "事业部")
    @ApiModelProperty(value = "事业部",notes = "事业部")
    private String bu ;
    @Excel(name = "信贷范围", cellType = Excel.ColumnType.STRING, prompt = "信贷范围")
    @ApiModelProperty(value = "信贷范围",notes = "信贷范围")
    private String kkber ;
    @Excel(name = "集团", cellType = Excel.ColumnType.STRING, prompt = "集团")
    @ApiModelProperty(value = "集团",notes = "集团")
    private String konzs ;
    @Excel(name = "系统", cellType = Excel.ColumnType.STRING, prompt = "系统")
    @ApiModelProperty(value = "系统",notes = "系统")
    private String kdgrp ;

    @Excel(name = "单据类型", cellType = Excel.ColumnType.NUMERIC, prompt = "单据类型")
    @ApiModelProperty(value = "单据类型",notes = "单据类型1金税票号")
    private String doctyp;

    @TableField(exist = false)
    @ApiModelProperty(value = "单据类型描述")
    private String doctypTxt;

    @Excel(name = "SAP金税票号", cellType = Excel.ColumnType.STRING, prompt = "SAP金税票号")
    @ApiModelProperty(value = "SAP金税票号",notes = "SAP金税票号")
    private String invoicenum ;

    @Excel(name = "SAP发票未清金额", cellType = Excel.ColumnType.NUMERIC, prompt = "SAP发票未清金额")
    @ApiModelProperty(value = "SAP发票未清金额",notes = "SAP发票未清金额")
    private BigDecimal wrbtrVat ;

    @Excel(name = "共享修正金额", cellType = Excel.ColumnType.NUMERIC, prompt = "共享修正金额")
    @ApiModelProperty(value = "共享修正金额",notes = "共享修正金额")
    private BigDecimal shareAmount ;


    @ApiModelProperty(value = "单据金额",notes = "单据金额")
    private BigDecimal docAmount ;

    @Excel(name = "开具增值税发票日期", cellType = Excel.ColumnType.STRING, prompt = "开具增值税发票日期")
    @ApiModelProperty(value = "开具增值税发票日期",notes = "开具增值税发票日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date zivdate ;

    @Excel(name = "结算单号", cellType = Excel.ColumnType.NUMERIC, prompt = "结算单号")
    @ApiModelProperty(value = "结算单号",notes = "结算单号")
    private String djbh;

    @Excel(name = "记账凭证编号", cellType = Excel.ColumnType.STRING, prompt = "记账凭证编号")
    @ApiModelProperty(value = "记账凭证编号")
    private String belnrZq;

    @Excel(name = "记账凭证财年", cellType = Excel.ColumnType.STRING, prompt = "记账凭证财年")
    @ApiModelProperty(value = "记账凭证财年")
    private String gjahrZq ;

    @ApiModelProperty(value = "SAP入账日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date vbelnDate;

    @Excel(name = "清账凭证编号", cellType = Excel.ColumnType.STRING, prompt = "清账凭证编号")
    @ApiModelProperty(value = "清账凭证编号",notes = "清账凭证编号")
    private String belnrQz ;

    @Excel(name = "清账凭证财年", cellType = Excel.ColumnType.STRING, prompt = "清账凭证财年")
    @ApiModelProperty(value = "清账凭证财年",notes = "清账凭证财年")
    private String gjahrQz ;

    @ApiModelProperty(value = "商联推送，客户直连回款发票，回款账扣ID")
    private Long slId;

    @ApiModelProperty(value = "商联数据来源D是账扣表，I是发票表")
    private String dataSource;

    @ApiModelProperty(value = "是否包含尾差，1包含，0不包含")
    private Integer hasLimitAmount;

    @ApiModelProperty(value = "尾差金额,Y包含，N不包含")
    @TableField(exist = false)
    private String hasLimitAmountTxt;

    @ApiModelProperty(value = "通过记账凭证返回凭证号、预提号生产SID,用于冲销操作")
    private String sid;

    @ApiModelProperty(value = "调用SAP服务时传送的行号",notes = "调用SAP服务时传送的行号")
    private String toeccLinenum ;

    @ApiModelProperty(value = "sap记账清账接口返回type",notes = "sap记账清账接口返回type")
    private String toeccType ;

    @Excel(name = "sap接口返回消息", cellType = Excel.ColumnType.STRING, prompt = "sap接口返回消息")
    @ApiModelProperty(value = "sap接口返回消息",notes = "sap接口返回消息")
    private String toeccMsg ;

    @ApiModelProperty(value = "sap记账返回type",notes = "sap记账返回type")
    private String toeccTypeJz;

    @Excel(name = "sap记账返回消息", cellType = Excel.ColumnType.STRING, prompt = "sap记账返回消息")
    @ApiModelProperty(value = "sap记账返回消息",notes = "sap记账返回消息")
    private String toeccMsgJz;

    @TableField(exist = false)
    @ApiModelProperty(value = "应收明细在途单据编号")
    private String handledBusinessId;

    @ApiModelProperty(value = "行项目唯一标识")
    @TableField(exist = false)
    private String payItemKey;

    @TableField(exist = false)
    @ApiModelProperty(value = "1业务操作，0业务不可操作",notes = "1业务操作，0业务不可操作")
    private Integer chack;

    @TableField(exist = false)
    @ApiModelProperty(value = "用于记录行项目中使用的金额")
    private BigDecimal usedAmount;

    @ApiModelProperty(value = "特殊总账标识")
    @TableField(exist = false)
    private String umskz;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "回款明细获取流程单据号")
    private String pcBusinessId;

    @ApiModelProperty(value = "回款明细获取流程发票行项目id")
    private Long pcInvoiceId;

    @ApiModelProperty(value = "回款明细获取流程发票是否部分清账，1是，0否")
    private Integer pcPartStac;

    @ApiModelProperty(value = "SAP发票金额（含税）")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal sapVatAmount;
}