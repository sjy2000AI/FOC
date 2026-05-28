package cn.wilmar.acrc.domain.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
public class AcrcCheckInvoiceQueryDTO implements Serializable {
    /**
     * 销售组织对应公司代码
     */
    @ApiModelProperty(value = "销售组织对应公司代码")
    private String bukrs;

    /**
     * 销售组织代码
     */
    @ApiModelProperty(value = "销售组织代码")
    private String salesOrg;

    /**
     * 事业部代码
     */
    @ApiModelProperty(value = "事业部代码")
    private String bu;

    /**
     * 客户代码
     */
    @ApiModelProperty(value = "客户代码")
    private String customer;

    /**
     * 集团
     */
    @ApiModelProperty(value = "集团")
    private String grpDesc;

    /**
     * 提单
     */
    @ApiModelProperty(value = "提单")
    @TableField("bol_no")
    private String bolNo;

    /**
     * 销售订单
     */
    @ApiModelProperty(value = "销售订单")
    @TableField("sales_order")
    private String salesOrder;

    /**
     * 物料编码
     */
    @ApiModelProperty(value = "物料编码")
    private String materialCode;

    /**
     * 物料产线编码
     */
    @ApiModelProperty(value = "物料产线编码")
    private String materialProdLineCode;

    /**
     * 系统发票
     */
    @ApiModelProperty(value = "系统发票")
    private String sysInvoice;

    /**
     * 系统发票列表
     */
    @ApiModelProperty(value = "系统发票列表")
    private List<String> sysInvoiceList;

    /**
     * 系统发票日期
     */
    @ApiModelProperty(value = "系统发票日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date sysInvoiceDateBegin;

    /**
     * 系统发票日期
     */
    @ApiModelProperty(value = "系统发票日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date sysInvoiceDateEnd;

    /**
     * 提单人
     */
    @ApiModelProperty(value = "提单人")
    private String operator;

    /**
     * 单据日期
     */
    @ApiModelProperty(value = "单据日期")
    private String operatorDate;
}
