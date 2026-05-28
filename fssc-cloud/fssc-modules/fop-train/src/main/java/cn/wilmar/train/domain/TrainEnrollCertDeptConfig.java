package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 报名管理-岗位资质配置（部门 + 组别 + 资质名称）
 */
@TableName("train_enroll_cert_dept_config")
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class TrainEnrollCertDeptConfig extends BaseEntity {

    private String id;

    /** 部门ID（唯一） */
    private Long deptId;

    /** 部门名称（快照，便于展示） */
    @Excel(name = "部门")
    private String deptName;

    /** 组别（用户维护的展示字段） */
    @Excel(name = "组别")
    private String teamName;

    /** 生效日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "生效日期", width = 20, dateFormat = "yyyy-MM-dd")
    private Date effectiveStart;

    /** 失效日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "失效日期", width = 20, dateFormat = "yyyy-MM-dd")
    private Date effectiveEnd;

    /** 资质名称字典键值（dict_value） */
    private String certificateValue;

    /** 资质名称字典标签（dict_label） */
    @Excel(name = "资质名称")
    private String certificateLabel;

    /**
     * 状态（不落库，列表展示用）：not_started / active / expiring / expired
     */
    @TableField(exist = false)
    private String status;
}

