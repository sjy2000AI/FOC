package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.ruoyi.common.core.annotation.Excel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DocumenSpilitReq {
    /**  */
    @Getter
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    @Getter
    private String secondId;

    /** 流程类型 */
    @Getter
    @Excel(name = "流程类型")
    private String flowtype;

    @Getter
    @Excel(name = "流程类型系数")
    private BigDecimal flowtypeParam;

    /** 业务类型 */
    @Getter
    @Excel(name = "业务类型")
    private String businesstype;

    @Getter
    @Excel(name = "业务类型系数")
    private BigDecimal businesstypeParam;

    /** 费用小类 */
    private List<String> costClass;

    @Getter
    @Excel(name = "费用小类系数")
    private BigDecimal costClassParam;

    /** 销售组织 */
    @Getter
    @Excel(name = "销售组织")
    private String sellOrg;

    @Getter
    private BigDecimal sellOrgParam;

    /** 集团 */
    @Getter
    @Excel(name = "集团")
    private String groupName;

    @Getter
    private BigDecimal groupNameParam;

    /** 系统 */
    @Getter
    @Excel(name = "系统")
    private String systemCode;

    @Getter
    private BigDecimal systemCodeParam;

    /** 客户 */
    @Getter
    @Excel(name = "客户")
    private String client;

    @Getter
    private BigDecimal clientParam;

    /** 开票方式 */
    @Getter
    @Excel(name = "开票方式", readConverterExp="0=贸易勾选,1=直接开票,2=对账前开票",combo={"贸易勾选","直接开票","对账前开票"})
    private String invoiceMethodTxt;

    @Getter
    private BigDecimal invoiceMethodTxtParam;


    /** 单据风险等级 */
    @Getter
    @Excel(name = "单据风险等级")
    private String documentRisk;

    @Getter
    @Excel(name = "单据风险等级系数")
    private BigDecimal documentRiskParam;

    /** 申请人信用等级 */
    @Getter
    @Excel(name = "申请人信用等级")
    private String applicantCredit;

    @Getter
    @Excel(name = "申请人信用等级系数")
    private BigDecimal applicantCreditParam;

    /** 智能审核结果 */
    @Getter
    @Excel(name = "智能审核结果", readConverterExp="1=通过,0=不通过")
    private String auditResultCvm;

    @Getter
    @Excel(name = "智能审核结果系数")
    private BigDecimal auditResultCvmParam;

    /** 是否人工审核 */
    @Getter
    @Excel(name = "是否人工审核")
    private Long auditIsPerson;

    /** 优先级 */
    @Getter
    @Excel(name = "优先级")
    private Long documentLevel;

    /** 一审 */
    @Getter
    @Excel(name = "一审")
    private String auditPostFirst;

    @Getter
    @Excel(name = "一审描述")
    @TableField(exist = false)
    private String auditPostFirstDesc;

    /** 二审 */
    @Getter
    @Excel(name = "二审")
    private String auditPostSecond;

    @Getter
    @Excel(name = "二审描述")
    @TableField(exist = false)
    private String auditPostSecondDesc;

    /** 二审 */
    @Excel(name = "二审是否生效")
    private Boolean isPostSecondActive;

    /** 二审生效条件【1 是岗位成熟度】 */
    @Getter
    @Excel(name = "二审生效条件【1 是岗位成熟度】")
    private String postSecondActiveCondition;

    /** 退单 */
    @Getter
    @Excel(name = "退单")
    private String auditPostReject;

    @Getter
    @Excel(name = "退单描述")
    @TableField(exist = false)
    private String auditPostRejectDesc;


    @Getter
    @Excel(name = "单据类型编码")
    private String documentTypeCode;

    @Getter
    @Excel(name = "单据类型描述")
    private String documentTypeDesc;

    @Getter
    @Excel(name = "特定岗位条件指标最小值")
    private BigDecimal levelMinScore;

    @Getter
    @Excel(name = "特定岗位条件指标最大值")
    private BigDecimal levelMaxScore;
    /** 是否删除 */
    @Getter
    @TableLogic
    private String isDeleted;

    @Getter
    @Version
    private String version;

    /** 备注 */
    @Getter
    private String remark;


    @Getter
    private BigDecimal levelScoreParam;
}
