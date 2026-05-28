package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 首页展示卡片配置对象 work_firstpage_config
 * 
 * @author lujunda
 * @date 2026-04-15
 */
@TableName("work_firstpage_config")
@Data
public class WorkFirstpageConfig extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private String id;

    /** 当前维度 */
    @Excel(name = "当前维度")
    private String currentDimension;

    /** 当前类型 */
    @Excel(name = "当前类型")
    private String currentType;

    /** 当前岗位 */
    @Excel(name = "当前岗位")
    private String currentPost;

    /** 当前可视：1是显示  2是不显示 */
    @Excel(name = "当前可视：1是显示  2是不显示")
    private String currentVisible;

    /** 是否删除 */
    @TableLogic
    private String isDeleted;

    /** 乐观锁版本号 */
    @Version
    private Long version;



}
