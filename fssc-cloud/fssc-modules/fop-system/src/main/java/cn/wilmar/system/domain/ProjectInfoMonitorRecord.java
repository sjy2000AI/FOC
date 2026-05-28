package cn.wilmar.system.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 项目监控日志对象 project_info_monitor_record
 * 
 * @author shijunyi
 * @date 2024-09-13
 */
@Data
public class ProjectInfoMonitorRecord extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 项目名称 */
    @Excel(name = "项目名称")
    private String projectName;

    /** 负责人 */
    @Excel(name = "负责人")
    private String ownerId;

    /** 检查项清单 */
    @Excel(name = "检查项清单")
    private String checkList;

    /** 是否检查邮箱【1是 0否】 */
    @Excel(name = "是否检查邮箱【1是 0否】")
    private Integer isCheckMail;

    /** 是否检查服务器log 【1是 0否】 */
    @Excel(name = "是否检查服务器log 【1是 0否】")
    private Integer isServiceLog;

    /** 是否修改业务跟进表【1是 0否】 */
    @Excel(name = "是否修改业务跟进表【1是 0否】")
    private Integer isBussinessFileModify;

    /** 当前是否检查邮箱OK【1是 0否】 */
    @Excel(name = "当前是否检查邮箱OK【1是 0否】")
    private Integer isCheckMailCurrent;

    /** 当前是否检查【1是 0否】 */
    @Excel(name = "当前是否检查【1是 0否】")
    private Integer isServiceLogCurrent;

    /** 当前是否运行【1是 0否】 */
    @Excel(name = "当前是否运行【1是 0否】")
    private Integer isDispatchRunCurrent;

    /** 当前是否修改业务跟进表OK【1是 0否】 */
    @Excel(name = "当前是否修改业务跟进表OK【1是 0否】")
    private Integer isBussinessFileModifyCurrent;

    /** 状态 */
    @Excel(name = "状态")
    private String status;

    /** 删除标志 */
    private Integer isDeleted;

    @TableField(exist = false)
    private String beginDatetime;
    @TableField(exist = false)
    private String endDatetime;
    @TableField(exist = false)
    private String dateTimeSort;

}
