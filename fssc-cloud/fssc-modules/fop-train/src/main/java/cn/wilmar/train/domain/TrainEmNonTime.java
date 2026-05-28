package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 员工非作业信息接口对象 train_em_non_time
 * 
 * @author kongjie
 * @date 2024-04-26
 */
@Data
@TableName("train_em_non_time")
public class TrainEmNonTime extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 序号 */
    private Long id;

    /** 流程编号 */
    @Excel(name = "流程编号")
    private String lcbh;

    /** 申请人 */
    @Excel(name = "申请人")
    private String sqr;

    /** 人员编号 */
    @Excel(name = "人员编号")
    private String rybh;

    /** 申请日期 */
    @Excel(name = "申请日期")
    private String sqrq;

    @TableField(exist = false)
    private String beginDatetime;

    @TableField(exist = false)
    private String endDatetime;

    @TableField(exist = false)
    private String sqrqSort;

    /** 隶属公司 */
    @Excel(name = "隶属公司")
    private String lsgs;

    /** 隶属部门 */
    @Excel(name = "隶属部门")
    private String lsbm;

    /** 非作业时间类型 */
    @Excel(name = "非作业时间类型")
    private String fsdsjlx;

    /** 备注 */
    @Excel(name = "备注")
    private String bz;

    /** 开始日期 */
    @Excel(name = "开始日期")
    private String yjksrq;

    /** 开始时间 */
    @Excel(name = "开始时间")
    private String yjkssj;

    /** 结束日期 */
    @Excel(name = "结束日期")
    private String yjjsrq;

    /** 结束时间 */
    @Excel(name = "结束时间")
    private String yjjssj;

    /** 申请时长(小时) */
    @Excel(name = "申请时长(小时)")
    private String sqsc;

    /** 是否删除 */
    @TableLogic
    private String isDeleted;

}
