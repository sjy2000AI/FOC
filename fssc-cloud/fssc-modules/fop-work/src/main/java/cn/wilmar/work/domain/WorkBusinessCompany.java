package cn.wilmar.work.domain;

import java.util.Date;
import java.util.List;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 上线企业对象 work_business_company
 * 
 * @author shijunyi
 * @date 2026-01-16
 */
@TableName(value = "work_business_company")
@Data
public class WorkBusinessCompany extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 流程单号 */
    @Excel(name = "流程单号")
    private String businessId;

    /** 发生时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "发生时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createAt;

    /** 业务单据号 */
    @Excel(name = "业务单据号")
    private String appealBusinessId;

    /** 稽核岗 */
    @Excel(name = "稽核岗")
    private String rejectByTxt;

    /** 单据问题大类 */
    @Excel(name = "单据问题大类")
    private String rejectTypeTxt;

    /** 单据问题小类 */
    @Excel(name = "单据问题小类")
    private String rejectSubTypeTxt;

    /** 退单意见 */
    @Excel(name = "退单意见")
    private String approveComments;

    /** 公司 */
    private String companyTxt;

    /** 申请人 */
    private String applicantTxt;

    /** 审批人 */
    private String approvers;

    /** 提单人联系方式 */
    private String createByContact;

    /** 申诉类型 */
    private String appealTypeTxt;

    /** 申诉原因 */
    private String appealReason;

    /** 申诉确认结果 */
    private String isAppeal;

    /** 原因类型 */
    private String reasonType;

    /** 原因类型 */
    private String reasonTypeTxt;

    /** 补充说明 */
    private String addtion;

    /** 推送次数 */
    private Integer pushTimes;

    @TableField(exist = false) // 关键注解：告诉MyBatis-Plus该字段非数据库列
    private String[] xcNodeNameDb;
    /** 瑕疵责任节点 */
    private String xcNodeName;

    /** 任务实例id */
    private String taskInstanceId;

    /** 乐观锁版本号 */
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    private String isDeleted;


    /** 是否删除 1表示是 0表示否 */
    private String billFlag;

    @TableField(exist = false)
    private List<FocCompanyInfo> FocInfos;

    @TableField(exist = false)
    private List<CompanyInfo> Infos;
}
