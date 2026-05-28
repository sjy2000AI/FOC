package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.util.List;

/**
 * 考勤结算对象 train_oa_record
 *
 * @author shijunyi
 * @date 2024-06-28
 */
@Data
@TableName("train_oa_record")
public class TrainOaRecord extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 序号 */
    private String id;

    /** 用户id */
    private Long userId;

    /** 用户名 */
    @Excel(name = "用户名")
    private String userName;

    /** 域账号 */
    private String systemName;

    /** 部门id */
    private Long deptId;

    @TableField(exist = false)
    private List deptList;

    /** 部门名 */
    @Excel(name = "部门名")
    private String deptName;

    /** 组别 */
    @Excel(name = "组别")
    private String teamName;

    /** 出勤月份 */
    @Excel(name = "出勤月份")
    private String attendanceMonth;

    /** 月工作日 */
    @Excel(name = "月工作日（天）")
    private String workDays;

    /** 结薪天数 */
    @Excel(name = "结薪天数（天）")
    private String setteleDays;

    /** 出勤天数 */
    @Excel(name = "出勤天数（天）")
    private String attendanceDay;

    /** 公司假 */
    @Excel(name = "公司假（天）")
    private String companyDays;

    /** 调休天数 */
    @Excel(name = "调休（天）")
    private String restDays;

    /** 年假 */
    @Excel(name = "年假（天）")
    private String yearDays;

    /** 其他福利假 */
    @Excel(name = "其他福利假（天）")
    private String otherDays;

    /** 病假 */
    @Excel(name = "病假（天）")
    private String sickDays;

    /** 事假 */
    @Excel(name = "事假（天）")
    private String businessDays;

    /** 旷工天数 */
    @Excel(name = "旷工（天）")
    private String exsitDays;

    /** 平均加班时长 */
    @Excel(name = "平时加班时长（小时）")
    private String averageTime;

    /** 周末加班时长 */
    @Excel(name = "周末加班时长（小时）")
    private String weekendTime;

    /** 法定加班时长 */
    @Excel(name = "法定加班时长（小时）")
    private String lawTime;

    /** 加班合计 */
    @Excel(name = "加班合计（小时）")
    private String totalTime;

    /** 非审单时长 */
    @Excel(name = "非审单时长（小时）")
    private String unnormalTime;

    /** 是否确认 */
    @Excel(name = "是否确认",readConverterExp = "1=是,0=否")
    private String isRight;

    /** 实习生 */
    private String userPost;

    /** 签名 */
    private String sign;

    private String remark;

    private Integer isReportState;

    /** 是否删除 */
    @TableLogic
    private String isDeleted;



}
