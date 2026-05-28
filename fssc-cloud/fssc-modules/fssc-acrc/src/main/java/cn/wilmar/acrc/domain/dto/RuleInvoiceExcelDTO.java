package cn.wilmar.acrc.domain.dto;

import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: RuleInvoiceExcelDTO
 * @Description: 导入模板封装bean
 * @Author: guofeng5
 * @CreateAt: 2024-01-08 18:07
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2024-01-08 18:07
 * @Comments: 开票信息信息导入模板封装bean
 * @version: V1.0
 */
@Data
@NoArgsConstructor
public class RuleInvoiceExcelDTO extends BaseEntity implements Serializable {
    @Excel(name = "salesOrg", cellType = Excel.ColumnType.STRING, prompt = "*销售组织")
    private String salesOrg;
    @Excel(name = "bu", cellType = Excel.ColumnType.STRING, prompt = "*事业部")
    private String bu;
    @Excel(name = "customer", cellType = Excel.ColumnType.STRING, prompt = "*客户")
    private String customer;
    @Excel(name = "grpDesc", cellType = Excel.ColumnType.STRING, prompt = "集团")
    private String grpDesc;
    @Excel(name = "sysCode", cellType = Excel.ColumnType.STRING, prompt = "系统")
    private String sysCode;
    @Excel(name = "开票前置-弃用", cellType = Excel.ColumnType.STRING, prompt = "开票前置")
    private String preInvoice;
    @Excel(name = "invoiceMethod", cellType = Excel.ColumnType.STRING, prompt = "*开票方式")
    private String invoiceMethod;
    // 主数据获取：开票类型
    @Excel(name = "invoiceType", cellType = Excel.ColumnType.STRING, prompt = "开票类型")
    private String invoiceType;
    @Excel(name = "singleInvoiceMerge", cellType = Excel.ColumnType.STRING, prompt = "*单张发票合并规则")
    private String singleInvoiceMerge;
    @Excel(name = "separInvoice", cellType = Excel.ColumnType.STRING, prompt = "*借项单独开票")
    private String separInvoice;
    @Excel(name = "separInvoiceRemark", cellType = Excel.ColumnType.STRING, prompt = "原因")
    private String separInvoiceRemark;

    @Excel(name = "manualModifyInvoice", cellType = Excel.ColumnType.STRING, prompt = "*是否人工修改开票")
    private String manualModifyInvoice;

    @Excel(name = "manualInvoiceRequirement", cellType = Excel.ColumnType.STRING, prompt = "人工开票要求")
    private String manualInvoiceRequirement;

    // 是否显示折扣行-弃用
    @Excel(name = "displayDiscountLine", cellType = Excel.ColumnType.STRING, prompt = "是否显示折扣行")
    private String displayDiscountLine;
    @Excel(name = "itemsInvoiceMerge", cellType = Excel.ColumnType.STRING, prompt = "发票行项目合并规则")
    private String itemsInvoiceMerge;
    @Excel(name = "singleInvoiceSplit", cellType = Excel.ColumnType.STRING, prompt = "单张发票拆分规则")
    private String singleInvoiceSplit;
    @Excel(name = "invoiceLimit", cellType = Excel.ColumnType.NUMERIC, prompt = "客户开票限额")
    private BigDecimal invoiceLimit;
    @Excel(name = "limitNum", cellType = Excel.ColumnType.STRING, prompt = "客户开票限量")
    private BigDecimal limitNum;
    @Excel(name = "limitUnit", cellType = Excel.ColumnType.STRING, prompt = "限量单位")
    private String limitUnit;
    @Excel(name = "invoiceRemark", cellType = Excel.ColumnType.STRING, prompt = "发票备注内容")
    private String invoiceRemark;
    @Excel(name = "isTicketSubmitAttachment", cellType = Excel.ColumnType.STRING, prompt = "*是否需要交票附件")
    private String isTicketSubmitAttachment;
    @Excel(name = "ticketAttachmentType", cellType = Excel.ColumnType.STRING, prompt = "交票附件盖章类型")
    private String ticketAttachmentType;
    // 交票附件盖章要求
    @Excel(name = "ticketAttachmentRequirement", cellType = Excel.ColumnType.STRING, prompt = "具体要求")
    private String ticketAttachmentRequirement;
    @Excel(name = "ticketAttachmentFeedback", cellType = Excel.ColumnType.STRING, prompt = "*客户是否反馈收票证明")
    private String ticketAttachmentFeedback;
    @Excel(name = "isNeedTicketRecording", cellType = Excel.ColumnType.STRING, prompt = "*是否需录票")
    private String isNeedTicketRecording;
    @Excel(name = "ticketRecordingRemark", cellType = Excel.ColumnType.STRING, prompt = "企业录票原因")
    private String ticketRecordingRemark;
}