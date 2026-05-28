package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 岗位资质报名记录 train_enroll_register
 */
@TableName("train_enroll_register")
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class TrainEnrollRegister extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Excel(name = "考生姓名")
    private String userName;

    @Excel(name = "员工编号")
    private String userCode;

    @Excel(name = "部门ID")
    private Long deptId;

    @Excel(name = "部门")
    private String deptName;

    @Excel(name = "组别")
    private String teamName;

    /** 资质名称字典值 train_certificate_name */
    private String certificateName;

    /** 岗位类型字典值 train_certificate_posttype */
    private String postType;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "计划考试日期", width = 16, dateFormat = "yyyy-MM-dd")
    private Date planExamDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "报名截止日期", width = 16, dateFormat = "yyyy-MM-dd")
    private Date registerDeadline;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "报名日期", width = 16, dateFormat = "yyyy-MM-dd")
    private Date registerDate;

    /* ========== 查询条件（不落库） ========== */

    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date planExamDateStart;

    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date planExamDateEnd;

    /** 逗号分隔，多选组别 */
    @TableField(exist = false)
    private String teamNames;

    /** 逗号分隔，多选部门组别ID */
    @TableField(exist = false)
    private String deptList;

    /** 逗号分隔，资质 dict_value */
    @TableField(exist = false)
    private String certificateNames;

    /** 逗号分隔，岗位类型 */
    @TableField(exist = false)
    private String postTypes;
}
