package cn.wilmar.system.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 业务需求对象 pro_demand
 *
 * @author lujunda
 * @date 2024-11-18
 */
@Data
public class proDemand extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 项目信息ID */
    private String id;

    /** 需求编码 */
    @Excel(name = "需求编码")
    private String demandCoding;

    /** 需求提出时间 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    @Excel(name = "需求提出时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date demandTime;

    /** 请求人/提出人 */
    @Excel(name = "需求提出人")
    private String requestor;

    /** 登记/跟进人 */
    @Excel(name = "需求登记/跟进人")
    private String demandFollow;

    /** 提出公司 */
    @Excel(name = "提出公司")
    private String demandRequestCompany;

    /** 提交部门 */
    @Excel(name = "提交部门")
    private String demandDepartment;

    /** 组别 */
    @Excel(name = "组别")
    private String demandConstituencies;

    /** 是否项目 */
    @Excel(name = "是否项目")
    private String isProject;

    /** 业务模块 */
    @Excel(name = "业务模块")
    private String demandType;

    /** 作业环节 */
    @Excel(name = "作业环节")
    private String demandObjective;

    /** 涉及卖场 */
    @Excel(name = "涉及卖场")
    private String demandScope;

    /** 影响系统 */
    @Excel(name = "影响系统")
    private String demandSystem;

    /** 现状描述 */
    @Excel(name = "现状")
    private String demandDesc;

    /** 建议方案 */
    @Excel(name = "建议方案")
    private String suggestedScenary;

    /** 需求/预期收益 */
    @Excel(name = "需求/预期收益")
    private String demandIncome;

    /** 优化类型 */
    @Excel(name = "优化类型")
    private String optimizationType;

    /** 共享预期节约人天/年 */
    @Excel(name = "共享预期节约人天/年")
    private BigDecimal incomeDays;

    /** 业务预期节约人天/年 */
    @Excel(name = "业务预期节约人天/年")
    private BigDecimal incomeDaysBussiness;

    /** 实际共享收益人天 */
    @Excel(name = "实际共享收益人天")
    private BigDecimal incomeDaysFsscActual;

    /** 实际业务收益人天 */
    @Excel(name = "实际业务收益人天")
    private BigDecimal incomeDaysBussinessActual;

    /** 实际节约人天/年（前端业务） */
    @Excel(name = "实际节约人天/年（前端业务）")
    private BigDecimal incomeDaysFrontBussiness;

    /** 部门负责人 */
    @Excel(name = "部门负责人")
    private String departmentLeader;

    /** 业务部门意见 */
    @Excel(name = "部门初审意见")
    private String departmentRecommend;

    /** 提交时是否实施 */
    @Excel(name = "提交时是否实施")
    private String demandLine;

    /** 流程与系统管理部评估人 */
    @Excel(name = "流程与系统管理部评估人")
    private String departmentalEvaluators;

    /** 审核人 */
    @Excel(name = "审核人")
    private String developReviewers;

    /** 开发评估时间 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    @Excel(name = "开发评估时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date developReviewTime;

    /** 开发评估结果 */
    @Excel(name = "开发评估结果")
    private String developReviewFlag;

    /** 评估开发人天 */
    @Excel(name = "评估开发人天")
    private BigDecimal developDays;

    /** 评估意见 */
    @Excel(name = "评估意见")
    private String developAppraisalOpinion;

    /** 需求类型 */
    @Excel(name = "需求类型")
    private String projectType;

    /** 项目名称 */
    @Excel(name = "项目名称")
    private String projectName;

    /** 优先级 */
    @Excel(name = "优先级")
    private String level;

    /** 需求来源 */
    @Excel(name = "需求来源")
    private String demandSource;

    /** 需求概要 */
    @Excel(name = "需求概要")
    private String demandSummary;

    /** 需求文档地址 */
    @Excel(name = "需求文档地址")
    private String fileUrl;

    /** 修改蓝图 */
    @Excel(name = "修改蓝图")
    private String developBlueprint;

    /** 修改操作手册 */
    @Excel(name = "修改操作手册")
    private String developOperationManual;

    /** 方案是否需细化 */
    @Excel(name = "方案是否需细化")
    private String planRefined;

    /** 需求状态 【0 排期 1 开发 2 试运行 3 需求驳回】 */
    @Excel(name = "需求状态 【0 排期 1 开发 2 试运行 3 需求驳回】")
    private Long demandFlg;

    /** 排期时间 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    @Excel(name = "排期时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date expectTime;

    /** 开发人 */
    @Excel(name = "开发人")
    private String developName;

    /** 计划开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    @Excel(name = "计划开始时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date planStart;

    /** 计划结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    @Excel(name = "计划结束时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date planEnd;

    /** 实际开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    @Excel(name = "实际开始时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date actualStart;

    /** 实际开发人天 */
    @Excel(name = "实际开发人天")
    private BigDecimal actualDevelopDays;

    /** 实际结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    @Excel(name = "实际结束时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date actualEnd;

    /** 实际上线时间 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    @Excel(name = "实际上线时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date actualOnlineTime;

    /** 项目历程备注 */
    @Excel(name = "项目历程备注")
    private String projectRemark;

    /** 乐观锁版本号 */
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    private String isDeleted;

    /** 关键词 */
    private String demandKeyword;

    /** 需求名 */
    private String demandName;

    /** 部门 */
    private String department;

    /** 创建时间 */
    private Date createTime;

    /** 创建人员 */
    private String createBy;

    /** 更新时间 */
    private Date updateTime;
    /** 更新人员 */

    private String updateBy;
    /** $column.columnComment */

    private String demandRemark;

    /** $column.columnComment */
    private String output;

    /** $column.columnComment */
    private String outputPan;

    /** 项目编号 */
    @Excel(name = "项目编号")
    private String projectCode;

    /** 项目proDemandInfo存储记录 */
    @Getter
    @TableField(exist = false)
    public List<ProDemandInfo> ProDemandInfos;

    /** 项目proInfo存储记录 */
    @Getter
    @TableField(exist = false)
    public List<ProInfo> Infos;
}
