package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;

import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 问卷调查配置数据表
 * @TableName sys_survey
 */
@TableName(value ="sys_survey")
@Data
public class SysSurvey extends BaseEntity implements Serializable {
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 问卷标题
     */
    private String surveyTitle;

    /**
     * 问卷开始时间
     */
    private Date surveyBegin;

    /**
     * 问卷结束时间
     */
    private Date surveyEnd;

    /**
     * 状态（N 开启 Y 关闭）
     */
    private String status;

    /**
     * 问卷内容
     */
    private String surveyContent;

    /**
     * 问卷地址
     */
    @TableField(exist = false)
    private String surveyUrl;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}