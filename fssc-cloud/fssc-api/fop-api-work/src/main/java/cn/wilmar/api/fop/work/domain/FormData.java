package cn.wilmar.api.fop.work.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 提交到FOC审核的表单内容
 * @date 2024/4/9 15:18
 */
@NoArgsConstructor
@Data
public class FormData implements Serializable {
    @Serial
    private static final long serialVersionUID = 4363976673116953852L;

    @JsonProperty("reason")
    private String reason;

    @JsonProperty("compayid")
    private String companyId;

    @ApiModelProperty("公司描述")
    @JsonProperty("compayDesc")
    private String companyDesc;

    @ApiModelProperty("销售组织")
    @JsonProperty("sellOrg")
    private String sellOrg;

    @ApiModelProperty("销售组织名称")
    @JsonProperty("sellOrgName")
    private String sellOrgName;

    @ApiModelProperty("集团")
    @JsonProperty("groupName")
    private String groupName;

    @ApiModelProperty("事业部")
    @JsonProperty("businessDept")
    private String businessDept;

    @ApiModelProperty("事业部名称")
    @JsonProperty("businessDeptName")
    private String businessDeptName;

    @ApiModelProperty("客户")
    @JsonProperty("client")
    private String client;

    @ApiModelProperty("客户名称")
    @JsonProperty("clientName")
    private String clientName;

    @ApiModelProperty("系统")
    @JsonProperty("systemCode")
    private String systemCode;

    @ApiModelProperty("系统名称")
    @JsonProperty("systemName")
    private String systemName;

    @ApiModelProperty("开票方式")
    @JsonProperty("invoiceMethod")
    private String invoiceMethod;

    @ApiModelProperty("开票描述")
    @JsonProperty("invoiceMethodTxt")
    private String invoiceMethodTxt;

    @ApiModelProperty("业务线编码")
    @JsonProperty("serLineCode")
    private String serLineCode;

    @JsonProperty("level")
    private String level;

    @JsonProperty("document_risk")
    private String documentRisk;


    @NotEmpty(message = "pushTimes不可为空")
    @JsonProperty("pushTimes")
    private Integer pushTimes;

    @JsonProperty("applicant_level")
    private String applicantLevel;

    @NotEmpty(message = "documentNumber不可为空")
    @JsonProperty("documentNumber")
    private String documentNumber;

    // 表单号
    private Integer formId;

    private String taskNodeId;

    @JsonProperty("taskname")
    private String taskName;

    @JsonProperty("source")
    private String source;

    @JsonProperty("processType_desc")
    private String processtypeDesc;

    @JsonProperty("result_cvm1")
    private String resultCvm1;

    @JsonProperty("businesstype")
    private String businessType;

    @JsonProperty("applicant")
    private String applicant;

    @JsonProperty("applicantDesc")
    private String applicantDesc;

    @JsonProperty("submitter")
    private String submitter;

    @JsonProperty("submitterDesc")
    private String submitterDesc;

    @JsonProperty("payee")
    private String payee;

    @JsonProperty("businesstype_desc")
    private String businessTypeDesc;

    @JsonProperty("applydate")
    private Date applyDate;

    @JsonProperty("totalamout")
    private BigDecimal totalAmount;

    @JsonProperty("cost_type_desc")
    private String costTypeDesc;

    @JsonProperty("cost_Type")
    private String costType;

    @JsonProperty("is_cvm2")
    private String isCvm2;

    @JsonProperty("is_cvm1")
    private String isCvm1;

    @JsonProperty("processType")
    private String processType;

    @JsonProperty("originImageUrl")
    private List<String> originImageUrl;

    @JsonProperty("originAttachmentUrl")
    private List<String> originAttachmentUrl;

    @JsonProperty("isEpmTaskPool")
    private Boolean isEpmTaskPool;

    @JsonProperty("isResubmit")
    private Boolean isResubmit;

    @JsonProperty("documentBatchNo")
    private String documentBatchNo;

    @JsonProperty("turnover")
    private List<TurnoverDTO> turnOver;

    /**
     * 开票要求
     */
    @ApiModelProperty(value = "开票要求")
    @JsonProperty("invoiceRequire")
    private String invoiceRequire;

    /**
     * 票易通业务单号列表
     */
    @ApiModelProperty(value = "票易通业务单号列表")
    @JsonProperty("invoicePlatformBizOrderList")
    private String invoicePlatformBizOrderList;

    /**
     * 销项开票流程参数
     */
    @ApiModelProperty("销项开票流程参数, Y: 同意, N: 驳回, S: 开票成功, E:开票失败")
    @JsonProperty("invoiceProcParam")
    private String invoiceProcParam;

    /**
     * 客户业务订单类别
     */
    @ApiModelProperty("客户业务订单类别")
    @JsonProperty("customerBizOrderCategory")
    private String customerBizOrderCategory;

    @NoArgsConstructor
    @Data
    public static class TurnoverDTO implements Serializable {
        @Serial
        private static final long serialVersionUID = 5162582779081050893L;

        @JsonProperty("approver")
        private String approver;

        @JsonProperty("approverDesc")
        private String approverDesc;

        @JsonProperty("authorizer")
        private String authorizer;

        @JsonProperty("bussNodeName")
        private String bussNodeName;

        @JsonProperty("tasktime")
        private Date taskTime;

        @JsonProperty("approvetime")
        private Date approveTime;

        @JsonProperty("approveRes")
        private String approveRes;

        @JsonProperty("approveComment")
        private String approveComment;


    }
}
