package cn.wilmar.system.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.util.Date;

/**
 * 日检查项清单对象 project_info_monitor
 * 
 * @author shijunyi
 * @date 2024-09-10
 */
@Data
public class ProjectInfoMonitor extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 项目信息ID */
    private Long projectId;

    /** 项目名称 */
    @Excel(name = "项目名称")
    private String projectName;

    /** 项目code */
    @Excel(name = "项目code")
    private String projectCode;

    /** rpa名称 */
    @Excel(name = "rpa名称")
    private String rpaName;

    /** 部门 */
    @Excel(name = "部门")
    private String department;

    /** 负责人 */
    @Excel(name = "负责人")
    private String ownerId;

    /** 检查项清单 */
    @Excel(name = "检查项清单")
    private String checkList;

    /** 是否检查邮箱【1是 0否】 */
    @Excel(name = "是否检查邮箱【1是 0否】")
    private Integer isCheckMail;

    /** 当前是否检查邮箱OK【1是 0否】 */
    @Excel(name = "当前是否检查邮箱OK【1是 0否】")
    private Integer isCheckMailCurrent;

    /** 发件邮箱 */
    @Excel(name = "发件邮箱")
    private String mailSend;

    /** 收件邮箱 */
    @Excel(name = "收件邮箱")
    private String mailRecive;

    /** 邮箱主题 */
    @Excel(name = "邮箱主题")
    private String mailSubject;

    /** 服务器地址 */
    @Excel(name = "服务器地址")
    private String serviceAddress;

    /** 是否检查服务器log 【1是 0否】 */
    @Excel(name = "是否检查服务器log 【1是 0否】")
    private Integer isServiceLog;

    /** 当前是否检查【1是 0否】 */
    @Excel(name = "当前是否检查【1是 0否】")
    private Integer isServiceLogCurrent;

    /** 固定运行时间点 */
    @Excel(name = "固定运行时间点")
    private String dispatchRun;

    /** 当前是否运行【1是 0否】 */
    @Excel(name = "当前是否运行【1是 0否】")
    private Integer isDispatchRunCurrent;

    /** 下一运行时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "下一运行时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date nextRunTime;

    /** 业务跟进文件路径 */
    @Excel(name = "业务跟进文件路径")
    private String bussinessFilePath;

    /** 是否修改业务跟进表【1是 0否】 */
    @Excel(name = "是否修改业务跟进表【1是 0否】")
    private Integer isBussinessFileModify;

    /** 业务跟进表修改内容 */
    @Excel(name = "业务跟进表修改内容")
    private String bussinessFileModify;

    /** 当前是否修改业务跟进表OK【1是 0否】 */
    @Excel(name = "当前是否修改业务跟进表OK【1是 0否】")
    private Integer isBussinessFileModifyCurrent;

    /** 项目状态 */
    @Excel(name = "当前是否修改业务跟进表OK【1是 0否】")
    private String status ;

    /** 删除标志 */
    private Integer isDeleted;



}
