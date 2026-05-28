package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 审批意见-流程配置对象 work_approval_flow
 * 
 * @author kongjie
 * @date 2024-01-11
 */
@Data
public class ApprovalFlow extends BaseEntity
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

    /** 流程类型 */
    @Excel(name = "流程类型")
    private String processType;

    /** 业务类型 */
    @Excel(name = "业务类型")
    private String businessType;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    @Version
    private String version;

}
