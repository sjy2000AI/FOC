package cn.wilmar.acrc.domain.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description: 客户结算规则报表-开票数据
 * @Author: xinpu
 * @Date: 2024-08-06 20:29
 * @Version: v1.0
 **/
@ApiModel(value = "RuleReportInvoiceDto", description = "客户结算规则报表-开票数据")
@Data
public class RuleReportInvoiceDto {
    @ApiModelProperty(value = "唯一key", notes = "业务单号+数据库id")
    @ExcelIgnore
    private String ruleFormId;

    @ApiModelProperty(value = "业务单号")
    @ExcelIgnore
    private String businessId;

    //配置维度
    @ApiModelProperty(value = "销售组织", notes = "编码-描述")
    @ExcelProperty(value = "销售组织*")
    private String salesOrg;

    @ApiModelProperty(value = "事业部", notes = "编码-描述")
    @ExcelProperty(value = "事业部*")
    private String bu;

    @ApiModelProperty(value = "客户", notes = "编码-描述")
    @ExcelProperty(value = "客户*")
    private String customer;

    //基本信息
    @ApiModelProperty(value = "所属集团")
    @ExcelProperty(value = "所属集团*")
    private String grpDesc;

    @ApiModelProperty(value = "标准系统", notes = "编码-描述")
    @ExcelProperty(value = "标准系统*")
    private String sysCode;

    //开票前置条件
    @ApiModelProperty(value = "开票方式")
    @ExcelProperty(value = "开票方式*")
    private String invoiceMethod;

    @ApiModelProperty(value = "开票类型")
    @ExcelProperty(value = "开票类型*")
    private String invoiceType;

    //票面要求
    @ApiModelProperty(value = "单张发票合并规则")
    @ExcelProperty(value = "单张发票合并规则*")
    private String singleInvoiceMerge;

    @ApiModelProperty(value = "借项单独开票")
    @ExcelProperty(value = "借项单独开票*")
    private String separInvoice;

    @ApiModelProperty(value = "原因")
    @ExcelProperty(value = "原因")
    private String separInvoiceRemark;

    @ApiModelProperty(value = "是否人工修改开票，1为是，0为否")
    @ExcelProperty(value = "是否人工修改开票")
    private String manualModifyInvoice;

    @ApiModelProperty(value = "人工开票要求")
    @ExcelProperty(value = "人工开票要求")
    private String manualInvoiceRequirement;

    @ApiModelProperty(value = "发票行项目合并规则")
    @ExcelProperty(value = "发票行项目合并规则")
    private String itemsInvoiceMerge;

    @ApiModelProperty(value = "单张发票拆分规则")
    @ExcelProperty(value = "单张发票拆分规则")
    private String singleInvoiceSplit;

    @ApiModelProperty(value = "客户开票限额")
    @ExcelProperty(value = "客户开票限额")
    private BigDecimal invoiceLimit;

    @ApiModelProperty(value = "客户开票限量")
    @ExcelProperty(value = "客户开票限量")
    private BigDecimal limitNum;

    @ApiModelProperty(value = "限量单位")
    @ExcelProperty(value = "限量单位")
    private String limitUnit;

    //发票备注
    @ApiModelProperty(value = "发票备注内容")
    @ExcelProperty(value = "发票备注内容")
    private String invoiceRemark;

    //交票要求
    @ApiModelProperty(value = "交票时间", notes = "编码转描述")
    @ExcelIgnore
    private String submitInvoiceTime;

    @ApiModelProperty(value = "是否需要交票附件")
    @ExcelProperty(value = "是否需要交票附件*")
    private String isTicketSubmitAttachment;

    @ApiModelProperty(value = "交票附件数量")
    @ExcelIgnore
    private Integer ticketAttachmentNum;

    @ApiModelProperty(value = "交票附件盖章类型")
    @ExcelProperty(value = "交票附件盖章类型")
    private String ticketAttachmentType;

    @ApiModelProperty(value = "具体要求")
    @ExcelProperty(value = "具体要求")
    private String ticketAttachmentRequirement;

    @ApiModelProperty(value = "客户是否反馈收票证明")
    @ExcelProperty(value = "客户是否反馈收票证明*")
    private String ticketAttachmentFeedback;

    @ApiModelProperty(value = "是否需录票")
    @ExcelProperty(value = "是否需录票*")
    private String isNeedTicketRecording;

    @ApiModelProperty(value = "企业录票原因")
    @ExcelProperty(value = "企业录票原因")
    private String ticketRecordingRemark;

    //#592 对账规则添加订单渠道 2025-2-20 15:58:00-ymr
    @ApiModelProperty(value = "订单渠道")
    @ExcelIgnore
    private String orderChannel;

    @ApiModelProperty(value = "订单渠道描述")
    @ExcelIgnore
    private String orderChannelTxt;

}
