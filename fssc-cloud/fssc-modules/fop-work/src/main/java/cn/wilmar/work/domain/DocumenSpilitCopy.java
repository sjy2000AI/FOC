package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.*;

import java.math.BigDecimal;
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
public class DocumenSpilitCopy extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    @Getter
    private String id;

    /** 流程类型 */
    @Getter
    @Excel(name = "*流程类型")
    private String flowtype;


    /** 业务类型 */
    @Getter
    @Excel(name = "*业务类型")
    private String businesstype;


    /** 销售组织 */
    @Getter
    @Excel(name = "*销售组织")
    private String sellOrg;


    /** 集团 */
    @Getter
    @Excel(name = "*集团")
    private String groupName;



    /** 系统 */
    @Getter
    @Excel(name = "*系统")
    private String systemCode;



    /** 客户 */
    @Getter
    @Excel(name = "*客户")
    private String client;


    /** 开票方式 */
    @Getter
    @Excel(name = "*开票方式", combo={"直接开票","对账开票","贸易勾选","企业开票","通配"})
    private String invoiceMethodTxt;


    /** 单据风险等级 */
    @Getter
    @Excel(name = "*单据风险等级",combo={"高","中","低","通配"})
    private String documentRisk;



    /** 申请人信用等级 */
    @Getter
    @Excel(name = "*申请人信用等级",combo={"A","B","C","通配"})
    private String applicantCredit;


    /** 智能审核结果 */
    @Getter
    @Excel(name = "*智能审核结果",combo={"通过","不通过","通配"})
    private String auditResultCvm;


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

    @Excel(name = "特定岗位条件指标最小值")
    private BigDecimal levelMinScore;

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
    @Excel(name = "备注")
    private String remark;

    public void setId(String id) {
        this.id = id;
    }

    public void setFlowtype(String flowtype) {
        this.flowtype = flowtype;
    }

    public void setBusinesstype(String businesstype) {
        this.businesstype = businesstype;
    }

    public void setDocumentRisk(String documentRisk) {
        this.documentRisk = documentRisk;
    }

    public void setDocumentLevel(Long documentLevel) {
        this.documentLevel = documentLevel;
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
}
