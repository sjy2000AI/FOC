package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

import java.util.Date;
import java.util.List;

/**
 * 分单日志对象 work_documen_spilit_turnover
 * 
 * @author shijunyi
 * @date 2025-05-13
 */
@Data
public class DocumenSpilitTurnover extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private String id;

    /** 关联主表id */
    private String recordId;

    /** 归属服务 */
    @Excel(name = "归属服务")
    private String event;

    /** 功能模块 */
    @Excel(name = "功能模块")
    private String functionModue;

    /** 修改字段 */
    @Excel(name = "修改字段")
    private String changeType;

    /** 修改字段名 */
    @Excel(name = "修改字段名")
    private String changeName;

    /** 修改前的值 */
    @Excel(name = "修改前的值")
    private String oldValue;

    /** 修改后的值 */
    @Excel(name = "修改后的值")
    private String newValue;

    /** 修改人姓名 */
    @Excel(name = "修改人姓名")
    private String createName;

    /** 是否删除 */
    private String isDeleted;

    @TableField(exist = false)
    private List<Date> createTimeRange;

    @TableField(exist = false)
    private Date createTimeStart;

    @TableField(exist = false)
    private Date createTimeEnd;



}
