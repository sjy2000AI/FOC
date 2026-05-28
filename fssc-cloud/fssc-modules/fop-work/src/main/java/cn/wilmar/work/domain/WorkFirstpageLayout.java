package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 首页个人配置对象 work_firstpage_layout
 * 
 * @author lujunda
 * @date 2026-04-15
 */
@TableName("work_firstpage_layout")
@Data
public class WorkFirstpageLayout extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 用户Id */
    @Excel(name = "用户Id")
    private String userCode;

    /** 排版格式 */
    @Excel(name = "排版格式")
    private String layoutColumn;

    /** 对应模块 */
    @Excel(name = "对应模块")
    private String model;

    /** 乐观锁版本号 */
    @Version
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic
    private String isDeleted;



}
