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
 * 单据中rv单信息
 */
@ApiModel(value = "StacFormRvDetail",description = "单据中RV单信息")
@TableName(value="stac_form_rv_detail")
@Data
public class StacFormRvDetail extends BaseEntity implements Serializable {
    @ApiModelProperty(value = "主键")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Excel(name = "单据号", cellType = Excel.ColumnType.STRING, prompt = "单据号")
    @ApiModelProperty(value = "单据号",notes = "单据号")
    private String businessId ;

    @Excel(name = "行项目号", cellType = Excel.ColumnType.NUMERIC, prompt = "行项目号")
    @ApiModelProperty(value = "行项目号",notes = "行项目号")
    private Integer rvId ;

    @Excel(name = "公司代码", cellType = Excel.ColumnType.STRING, prompt = "公司代码")
    @ApiModelProperty(value = "公司代码",notes = "公司代码")
    private String bukrs ;

    @Excel(name = "*销售组织", cellType = Excel.ColumnType.STRING, prompt = "*销售组织")
    @ApiModelProperty(value = "销售组织",notes = "销售组织")
    private String vkorg ;

    @ApiModelProperty(value = "销售组织描述")
    private String vkorgTxt;

    @Excel(name = "客户", cellType = Excel.ColumnType.STRING, prompt = "客户")
    @ApiModelProperty(value = "客户",notes = "客户")
    private String kunnr ;

    @ApiModelProperty(value = "销售组织描述")
    private String kunnrTxt;

    @Excel(name = "信贷范围", cellType = Excel.ColumnType.STRING, prompt = "信贷范围")
    @ApiModelProperty(value = "信贷范围",notes = "信贷范围")
    private String kkber ;

    @ApiModelProperty(value = "事业部")
    private String bu ;

    @Excel(name = "信贷范围描述", cellType = Excel.ColumnType.STRING, prompt = "信贷范围描述")
    @ApiModelProperty(value = "信贷范围描述")
    @TableField(exist = false)
    private String kkberTxt;

    @Excel(name = "RV单号码", cellType = Excel.ColumnType.STRING, prompt = "RV单号码")
    @ApiModelProperty(value = "RV单号码",notes = "RV单号码")
    private String xblnr ;

    @Excel(name = "RV单记账日期", cellType = Excel.ColumnType.STRING, prompt = "RV单记账日期")
    @ApiModelProperty(value = "RV单记账日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date jzdat ;

    @ApiModelProperty(value = "记账日期年份")
    private String jzdatYear;

    @Excel(name = "未清凭证记账日期", cellType = Excel.ColumnType.STRING, prompt = "未清凭证记账日期")
    @ApiModelProperty(value = "未清凭证记账日期",notes = "未清凭证记账日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date budat ;

    @Excel(name = "RV单剩余金额", cellType = Excel.ColumnType.NUMERIC, prompt = "RV单剩余金额")
    @ApiModelProperty(value = "RV单剩余金额",notes = "RV单剩余金额")
    private BigDecimal wrbtrrv ;

    @Excel(name = "银行流水金额", cellType = Excel.ColumnType.NUMERIC, prompt = "银行流水金额")
    @ApiModelProperty(value = "银行流水金额",notes = "银行流水金额")
    private BigDecimal amount ;

    @Excel(name = "银行流水号", cellType = Excel.ColumnType.STRING, prompt = "银行流水号")
    @ApiModelProperty(value = "银行流水号",notes = "银行流水号")
    private String bankrefid ;

    @Excel(name = "会计凭证编号", cellType = Excel.ColumnType.STRING, prompt = "会计凭证编号")
    @ApiModelProperty(value = "会计凭证编号",notes = "会计凭证编号")
    private String belnr ;

    @Excel(name = "会计凭证中的行项目号", cellType = Excel.ColumnType.STRING, prompt = "会计凭证中的行项目号")
    @ApiModelProperty(value = "会计凭证中的行项目号")
    private String buzei ;

    @Excel(name = "BR单号", cellType = Excel.ColumnType.STRING, prompt = "BR单号")
    @ApiModelProperty(value = "BR单号",notes = "BR单号")
    private String accno ;

    @Excel(name = "项目文本", cellType = Excel.ColumnType.STRING, prompt = "项目文本")
    @ApiModelProperty(value = "项目文本",notes = "项目文本")
    private String sgtxt ;

    @ApiModelProperty(value = "回款明细来源",notes = "回款明细来源")
    private String inforSources ;

    @Excel(name = "回款明细来源&清账方式", cellType = Excel.ColumnType.STRING, prompt = "回款明细来源&清账方式")
    @ApiModelProperty(value = "回款明细来源&清账方式")
    @TableField(exist = false)
    private String inforSourcesTxt;

    @ApiModelProperty(value = "清账方式",notes = "清账方式")
    private String cam ;

    @ApiModelProperty(value = "货币")
    private String waers;

    @ApiModelProperty(value = "会计年度")
    private String gjahr;
    @ApiModelProperty(value = "特别总账标识")
    private String umskz;

    @Excel(name = "清账状态", cellType = Excel.ColumnType.STRING, prompt = "清账状态")
    @ApiModelProperty(value = "清账状态",notes = "清账状态1已清账，0未清账")
    private String stacStatus ;

    @TableField(exist = false)
    @ApiModelProperty(value = "清账状态 状态,'1'（已清账）'2'（未处理）3、自动清账的行项目标记无需处理")
    private String stacStatusTxt;

    @ApiModelProperty(value = "1共享操作，0共享不可操作",notes = "1共享操作，0共享不可操作")
    private Integer fsscChack ;

    @ApiModelProperty(value = "1业务操作，0业务不可操作",notes = "1业务操作，0业务不可操作")
    private Integer busChack ;

    @Excel(name = "款项合并原业务单据号", cellType = Excel.ColumnType.STRING, prompt = "款项合并原业务单据号")
    @ApiModelProperty(value = "款项合并原业务单据号")
    private String originalBusId ;

    @Excel(name = "RV单清账数据编号", cellType = Excel.ColumnType.STRING, prompt = "RV单清账数据编号")
    @ApiModelProperty(value = "RV单清账数据编号",notes = "RV单清账数据编号")
    private String subProcBusid;

    @ApiModelProperty(value = "主流程RV单主键id")
    private Long originalId;

    @ApiModelProperty(value = "调用SAP服务时传送的行号",notes = "调用SAP服务时传送的行号")
    private String toeccLinenum;

    @ApiModelProperty(value = "附件编号", notes = "附件编号")
    private String attachmentId;

    @ApiModelProperty(value = "附件数量", notes = "附件数量")
    private Integer attachmentNum;

    @ApiModelProperty(value = "分组编码")
    private String groupNo;

    @ApiModelProperty(value = "是否部分清账，Y部分清账，N非部分清账")
    private String partStac;

    @ApiModelProperty(value = "部分清账原因")
    private String partStacReason;

    @ApiModelProperty(value = "备注")
    private String remarks;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    //提单人
    @TableField(exist = false)
    @ApiModelProperty(value = "提单人",notes = "提单人")
    private String applicantTxt ;
    //提单时间
    @TableField(exist = false)
    @ApiModelProperty(value = "提单时间",notes = "提单时间")
    private Date subProcCreateTime;
    //单据节点
    @TableField(exist = false)
    @ApiModelProperty(value = "单据节点",notes = "单据节点")
    private Date currentTaskNode;
    //单据状态
    @TableField(exist = false)
    @ApiModelProperty(value = "单据状态",notes = "单据状态")
    private String procStatus;

    @ApiModelProperty(value = "行项目唯一标识")
    @TableField(exist = false)
    private String rvItemKey;

    @ApiModelProperty(value = "匹配数据类型")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String mtchDataType;

}