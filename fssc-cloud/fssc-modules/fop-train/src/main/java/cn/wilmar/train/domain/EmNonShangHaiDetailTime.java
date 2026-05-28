package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 员工非作业信息接口对象（上海）
 * 
 * @author shijunyi
 * @date 2024-04-26
 */
@Data
@TableName("train_em_shanghai_non_time_detail")
public class EmNonShangHaiDetailTime extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 序号 */
    private Long id;

    /** 序号 */
    private String shanghaiId;

    /** 非作业时间类型 */
    @Excel(name = "非作业时间类型")
    private String fsdsjlx;

    /** 待办事项编号/JIRA号 */
    @Excel(name = "待办事项编号/JIRA号")
    private String dbsxbhjirah;

    /** 所属模块 */
    @Excel(name = "所属模块")
    private String szmk;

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
    private String sqscxs;

    /** 是否删除 */
    @TableLogic
    private String isDeleted;


}
