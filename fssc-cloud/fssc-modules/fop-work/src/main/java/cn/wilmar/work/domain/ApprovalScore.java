package cn.wilmar.work.domain;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 审批意见-扣分配置对象 work_approval_score (主表)
 * 
 * @author kongjie
 * @date 2024-01-11
 */
@Data
public class ApprovalScore extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 审批意见编码 */
    @Excel(name = "审批意见编码")
    private String approvalOpinionCode;

    /** 审批意见类型 */
    @Excel(name = "审批意见类型")
    private String approvalOpinionType;

    /** 审批意见 */
    @Excel(name = "审批意见")
    private String approvalOpinion;

    /** 审批意见大类 */
    @Excel(name = "审批意见大类")
    private String approvalOpinionClass;

    /** 审批意见小类 */
    @Excel(name = "审批意见小类")
    private String approvalOpinionSubclass;

    /** 扣分分值 */
    @Excel(name = "扣分分值", cellType= Excel.ColumnType.NUMERIC)
    private BigDecimal opinionScore;

    /** 强制重新审批【1 是 0 否】 */
    @Excel(name = "强制重新审批", readConverterExp="1=是,0=否", combo={"是","否"})
    private Integer isAgainApproval;

    /** 理论成绩 */
    @Excel(name = "扣分有效期(天)", cellType= Excel.ColumnType.NUMERIC)
    private BigDecimal opinionScoreValid;

    /** 是否重新计算有效期【1 是 0 否】 */
    @Excel(name = "是否重新计算有效期", readConverterExp="1=是,0=否", combo={"是","否"})
    private Integer isAgainValid;

    @Version
    private String version;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    private String remark;
}
