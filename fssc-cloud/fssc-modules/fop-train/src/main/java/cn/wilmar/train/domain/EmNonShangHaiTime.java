package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.util.List;

/**
 * 员工非作业信息接口对象（上海）
 * 
 * @author shijunyi
 * @date 2024-04-26
 */
@Data
@TableName("train_em_shanghai_non_time")
public class EmNonShangHaiTime extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 序号 */
    private Long ids;

    /** 序号 */
    private String id;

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

    /** 是否删除 */
    @TableLogic
    private String isDeleted;

    @TableField(exist = false)
    private List<EmNonShangHaiDetailTime> detail;

}
