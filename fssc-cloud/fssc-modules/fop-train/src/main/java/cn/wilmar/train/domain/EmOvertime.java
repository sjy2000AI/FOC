package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 员工请休假信息对象 train_em_leave
 * 
 * @author kongjie
 * @date 2024-03-19
 */
@Data
public class EmOvertime extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 序号 */
    private Long id;

    /** 流程编号 */
    @Excel(name = "流程编号")
    private String lcbh;

    /** 加班事由 */
    @Excel(name = "加班事由")
    private String jbsy;

    /** 员工姓名 */
    @Excel(name = "员工姓名")
    private String xm;

    /** 员工账号 */
    @Excel(name = "员工账号")
    private String zh;

    /** 人员编号 */
    @Excel(name = "人员编号")
    private String rybh;

    /** 隶属公司 */
    @Excel(name = "隶属公司")
    private String lsgs;

    /** 隶属部门 */
    @Excel(name = "隶属部门")
    private String lsbm;

    /** 申请日期 */
    @Excel(name = "申请日期")
    private String sqrq;

    @TableField(exist = false)
    private String beginDatetime;

    @TableField(exist = false)
    private String endDatetime;

    @TableField(exist = false)
    private String sqrqSort;

    /** 申请日期类型*/
    @Excel(name = "申请日期类型")
    private String sqrqxz;

    /** 折算方式 */
    @Excel(name = "折算方式")
    private String zsfs;

    /** 预计开始日期 */
    @Excel(name = "预计开始日期")
    private String yjksrq;

    /** 预计开始时间 */
    @Excel(name = "预计开始时间")
    private String yjkssj;

    /** 预计结束日期 */
    @Excel(name = "预计结束日期")
    private String yjjsrq;

    /** 预计结束时间 */
    @Excel(name = "预计结束时间")
    private String yjjssj;

    /** 实际开始日期 */
    @Excel(name = "实际开始日期")
    private String sjksrq;

    /** 结束时间 */
    @Excel(name = "实际开始时间")
    private String sjkssj;

    /** 实际结束日期 */
    @Excel(name = "实际结束日期")
    private String sjjsrq;

    /** 实际结束时间 */
    @Excel(name = "实际结束时间")
    private String sjjssj;

    /** 加班类型 */
    @Excel(name = "加班类型")
    private String jblx;

    /** 是否删除 */
    @TableLogic
    private String isDeleted;



}
