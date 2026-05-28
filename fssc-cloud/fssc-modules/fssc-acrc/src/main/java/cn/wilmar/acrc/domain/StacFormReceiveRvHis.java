package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 备份sap推送过来的rv单已推送流程或不需要推送流程的
 */
@TableName(value ="stac_form_receive_rv_his")
@Data
@ApiModel(value = "StacFormReceiveRvHis",description = "备份sap推送过来的rv单已推送流程或不需要推送流程的")
public class StacFormReceiveRvHis implements Serializable {
    @ApiModelProperty(value = "主键")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "单据号")
    private String businessId;

    @ApiModelProperty(value = "公司代码")
    private String bukrs;

    @ApiModelProperty(value = "销售组织")
    private String vkorg;

    @ApiModelProperty(value = "客户")
    private String kunnr;

    @ApiModelProperty(value = "信贷范围")
    private String kkber;

    @ApiModelProperty(value = "rv单号码")
    private String xblnr;

    @ApiModelProperty(value = "会计凭证编号")
    private String belnr;

    @ApiModelProperty(value = "会计凭证中的行项目数")
    private String buzei;

    @ApiModelProperty(value = "未清凭证记账日期")
    @JsonFormat(pattern = "yyyyMMdd")
    private Date budat;

    @ApiModelProperty(value = "rv单记账日期")
    @JsonFormat(pattern = "yyyyMMdd")
    private Date jzdat;

    @ApiModelProperty(value = "rv单剩余金额")
    private BigDecimal wrbtrRv;

    @ApiModelProperty(value = "银行流水号")
    private String bankrefid;

    @ApiModelProperty(value = "银行流水金额")
    private BigDecimal amount;

    @ApiModelProperty(value = "货币")
    private String waers;

    @ApiModelProperty(value = "br单号")
    private String accno;

    @ApiModelProperty(value = "项目文本")
    private String sgtxt;
    @ApiModelProperty(value = "事业部")
    private String bu ;
    @ApiModelProperty(value = "记账日期年份")
    private String jzdatYear;
    @ApiModelProperty(value = "清账方式")
    private String cam;
    @ApiModelProperty(value = "回款明细来源")
    private String inforSources;
    @ApiModelProperty(value = "回款明细来源描述")
    private String inforSourcesTxt;
    @ApiModelProperty(value = "清账状态")
    private String stacStatus;

    @ApiModelProperty(value = "申请人ad账号")
    private String uname;

    @ApiModelProperty(value = "发起流程标识0未发起，1已发起")
    private Integer startProcess;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyyMMdd")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    @JsonFormat(pattern = "yyyyMMdd")
    private Date updateTime;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}