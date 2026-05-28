package cn.wilmar.acrc.domain.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.core.web.domain.BaseEntity;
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
@ExcelIgnoreUnannotated
@NoArgsConstructor
public class RuleInvoiceTemplateDTO extends BaseEntity implements Serializable {
    @ExcelProperty(value = "*销售组织")
    private String salesOrg;
    @ExcelProperty(value = "*事业部")
    private String bu;
    @ExcelProperty(value = "*客户")
    private String customer;
    @ExcelIgnore
    private String grpDesc;
    @ExcelIgnore
    private String sysCode;
    @ExcelIgnore
    private String preInvoice;
    @ExcelProperty(value = "*开票方式")
    private String invoiceMethod;
    // 主数据获取：开票类型
    @ExcelProperty(value = "开票类型")
    private String invoiceType;
    @ExcelProperty(value = "*单张发票合并规则")
    private String singleInvoiceMerge;
    @ExcelProperty(value = "*借项单独开票")
    private String separInvoice;
    @ExcelProperty(value = "原因")
    private String separInvoiceRemark;

    @ExcelProperty(value = "*是否人工修改开票")
    private String manualModifyInvoice;

    @ExcelProperty(value = "人工开票要求")
    private String manualInvoiceRequirement;

    // 是否显示折扣行-弃用
    @ExcelProperty(value = "是否显示折扣行")
    private String displayDiscountLine;
    @ExcelProperty(value = "发票行项目合并规则")
    private String itemsInvoiceMerge;
    @ExcelProperty(value = "单张发票拆分规则")
    private String singleInvoiceSplit;
    @ExcelProperty(value = "客户开票限额")
    private BigDecimal invoiceLimit;
    @ExcelProperty(value = "客户开票限量")
    private BigDecimal limitNum;
    @ExcelProperty(value = "限量单位")
    private String limitUnit;
    @ExcelProperty(value = "发票备注内容")
    private String invoiceRemark;
    @ExcelProperty(value = "*是否需要交票附件")
    private String isTicketSubmitAttachment;
    @ExcelProperty(value = "交票附件盖章类型")
    private String ticketAttachmentType;
    // 交票附件盖章要求
    @ExcelProperty(value = "具体要求")
    private String ticketAttachmentRequirement;
    @ExcelProperty(value = "*客户是否反馈收票证明")
    private String ticketAttachmentFeedback;
    @ExcelProperty(value = "*是否需录票")
    private String isNeedTicketRecording;
    @ExcelProperty(value = "企业录票原因")
    private String ticketRecordingRemark;
}