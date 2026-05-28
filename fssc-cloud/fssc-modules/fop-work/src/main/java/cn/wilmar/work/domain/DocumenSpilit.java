package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 分单规则对象 work_documen_spilit 1
 *
 * @author kongjie111
 * @date 2024-01-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumenSpilit extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    @Getter
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 流程类型 */
    @Getter
    @Excel(name = "*流程类型")
    private String flowtype;

    @Getter
    private BigDecimal flowtypeParam;

    /** 业务类型 */
    @Getter
    @Excel(name = "*业务类型")
    private String businesstype;

    @Getter
    private BigDecimal businesstypeParam;

    /** 费用小类 */
    @Getter
    @Excel(name = "*费用小类")
    private String costClass;

    /** 费用小类 */
    @TableField(exist = false)
    private List<String> costClassList;

    @Getter
    private BigDecimal costClassParam;

    /** 销售组织 */
    @Getter
    @Excel(name = "*销售组织")
    private String sellOrg;

    @Getter
    private BigDecimal sellOrgParam;

    /** 集团 */
    @Getter
    @Excel(name = "*集团")
    private String groupName;

    @Getter
    private BigDecimal groupNameParam;

    /** 系统 */
    @Getter
    @Excel(name = "*系统")
    private String systemCode;

    @Getter
    private BigDecimal systemCodeParam;

    /** 客户 */
    @Getter
    @Excel(name = "*客户")
    private String client;

    @Getter
    private BigDecimal clientParam;

    /** 开票方式 */
    @Getter
    @Excel(name = "*开票方式", combo={"直接开票","对账开票","贸易勾选","企业开票","通配"})
    private String invoiceMethodTxt;

    @Getter
    private BigDecimal invoiceMethodTxtParam;

    /** 单据风险等级 */
    @Getter
    @Excel(name = "*单据风险等级",combo={"高","中","低","通配"})
    private String documentRisk;

    @Getter
    private BigDecimal documentRiskParam;

    /** 申请人信用等级 */
    @Getter
    @Excel(name = "*申请人信用等级",combo={"A","B","C","通配"})
    private String applicantCredit;

    @Getter
    private BigDecimal applicantCreditParam;

    /** 智能审核结果 */
    @Getter
    @Excel(name = "*智能审核结果",combo={"通过","不通过","通配"})
    private String auditResultCvm;

    @Getter
    private BigDecimal auditResultCvmParam;

    /** 是否人工审核 */
    @Getter
    @Excel(name = "*是否人工审核",readConverterExp = "1=是,0=否",combo={"是","否"})
    private Long auditIsPerson;

    /** 优先级 */
    @Getter
    @Excel(name = "*优先级",combo={"0","1","2","3","4","5"})
    private Long documentLevel;

    @Getter
    @Excel(name = "*单据类型编码")
    private String documentTypeCode;

    @Getter
    @Excel(name = "单据类型描述")
    private String documentTypeDesc;

    /** 一审 */
    @Getter
    @Excel(name = "*一审岗位代码")
    private String auditPostFirst;

    @Getter
    private String secondId;

    @Getter
    @Excel(name = "一审岗位名称")
    @TableField(exist = false)
    private String auditPostFirstDesc;

    /** 二审 */
    @Getter
    @Excel(name = "*二审岗位代码")
    private String auditPostSecond;

    @Getter
    @Excel(name = "二审岗位名称")
    @TableField(exist = false)
    private String auditPostSecondDesc;

    /** 二审 */
    private Boolean isPostSecondActive;

    /** 二审生效条件【1 是岗位成熟度】 */
    @Getter
    @Excel(name = "*二审生效条件",readConverterExp = "0=无,1=岗位成熟度为不成熟",combo={"无","岗位成熟度为不成熟"})
    private String postSecondActiveCondition;

    /** 退单 */
    @Getter
    @Excel(name = "*退单岗位代码")
    private String auditPostReject;

    @Getter
    @Excel(name = "退单岗位名称")
    @TableField(exist = false)
    private String auditPostRejectDesc;

    @Excel(name = "特定岗位条件指标最小值",width=30)
    private BigDecimal levelMinScore;

    @Excel(name = "特定岗位条件指标最大值",width=30)
    private BigDecimal levelMaxScore;

    @Excel(name = "创建人")
    private String createBy;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间",type = Excel.Type.EXPORT,dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @Excel(name = "最新修改人",type = Excel.Type.EXPORT)
    private String updateBy;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "最新修改时间",type = Excel.Type.EXPORT,dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;




    private BigDecimal levelScoreParam;

    /** 是否删除 */
    @Getter
    @TableLogic
    private String isDeleted;

    @Getter
    @Version
    private String version;


    /** 备注 */
    @Getter
    @Excel(name = "备注")
    private String remark;

    public void setId(String id) {
        this.id = id;
    }

    public void setFlowtype(String flowtype) {
        this.flowtype = flowtype;
    }

    public void setFlowtypeParam(BigDecimal flowtypeParam) {
        this.flowtypeParam = flowtypeParam;
    }

    public void setBusinesstype(String businesstype) {
        this.businesstype = businesstype;
    }

    public void setBusinesstypeParam(BigDecimal businesstypeParam) {
        this.businesstypeParam = businesstypeParam;
    }

    public void setCostClass(String costClass) {
        this.costClass = costClass;
    }

    public void setCostClassParam(BigDecimal costClassParam) {
        this.costClassParam = costClassParam;
    }

    public void setDocumentRisk(String documentRisk) {
        this.documentRisk = documentRisk;
    }

    public void setDocumentRiskParam(BigDecimal documentRiskParam) {
        this.documentRiskParam = documentRiskParam;
    }

    public void setApplicantCredit(String applicantCredit) {
        this.applicantCredit = applicantCredit;
    }

    public void setApplicantCreditParam(BigDecimal applicantCreditParam) {
        this.applicantCreditParam = applicantCreditParam;
    }

    public void setAuditResultCvm(String auditResultCvm) {
        this.auditResultCvm = auditResultCvm;
    }

    public void setAuditResultCvmParam(BigDecimal auditResultCvmParam) {
        this.auditResultCvmParam = auditResultCvmParam;
    }

    public void setAuditIsPerson(Long auditIsPerson) {
        this.auditIsPerson = auditIsPerson;
    }

    public void setDocumentLevel(Long documentLevel) {
        this.documentLevel = documentLevel;
    }

    public void setAuditPostFirst(String auditPostFirst) {
        this.auditPostFirst = auditPostFirst;
    }

    public void setAuditPostFirstDesc(String auditPostFirstDesc) {
        this.auditPostFirstDesc = auditPostFirstDesc;
    }

    public void setAuditPostSecond(String auditPostSecond) {
        this.auditPostSecond = auditPostSecond;
    }

    public void setAuditPostSecondDesc(String auditPostSecondDesc) {
        this.auditPostSecondDesc = auditPostSecondDesc;
    }

    public Boolean getPostSecondActive() {
        return isPostSecondActive;
    }

    public void setPostSecondActive(Boolean postSecondActive) {
        isPostSecondActive = postSecondActive;
    }

    public void setPostSecondActiveCondition(String postSecondActiveCondition) {
        this.postSecondActiveCondition = postSecondActiveCondition;
    }

    public void setAuditPostReject(String auditPostReject) {
        this.auditPostReject = auditPostReject;
    }

    public void setAuditPostRejectDesc(String auditPostRejectDesc) {
        this.auditPostRejectDesc = auditPostRejectDesc;
    }

    public void setDocumentTypeCode(String documentTypeCode) {
        this.documentTypeCode = documentTypeCode;
    }

    public void setDocumentTypeDesc(String documentTypeDesc) {
        this.documentTypeDesc = documentTypeDesc;
    }

    public void setIsDeleted(String isDeleted) {
        this.isDeleted = isDeleted;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public BigDecimal getLevelMinScore() {
        return levelMinScore;
    }

    public void setLevelMinScore(BigDecimal levelMinScore) {
        this.levelMinScore = levelMinScore;
    }

    public BigDecimal getLevelMaxScore() {
        return levelMaxScore;
    }

    public void setLevelMaxScore(BigDecimal levelMaxScore) {
        this.levelMaxScore = levelMaxScore;
    }

    public BigDecimal getLevelScoreParam() {
        return levelScoreParam;
    }

    public void setLevelScoreParam(BigDecimal levelScoreParam) {
        this.levelScoreParam = levelScoreParam;
    }
}
