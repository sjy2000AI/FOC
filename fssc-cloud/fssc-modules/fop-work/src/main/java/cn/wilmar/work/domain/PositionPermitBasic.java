package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;

import java.io.Serializable;
import java.util.Date;

/**
 * 基本权限信息对象 work_position_permit_basic
 */
@Data
@TableName("work_position_permit_basic")
public class PositionPermitBasic implements Serializable {
    private static final long serialVersionUID = 1L;

    /** id */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 员工编号 */
    private String userCode;

    /** 岗位类型：1 主岗 2 跨岗 3 兼岗 */
    private String postCode;

    /** 单据类型 */
    private String billType;

    /** 首次获得日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date firstGetDate;

    /** 最近更新日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date lastUpdateDate;

    /** 成熟期计算启始日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date maturityCalcStartDate;

    /** 失效日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date invalidDate;

    private String createBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    private String updateBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;
}

