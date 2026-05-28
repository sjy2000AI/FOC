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
public class EmLeave extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 序号 */
    private Long id;

    /** 流程编号 */
    @Excel(name = "流程编号")
    private String lcbh;

    /** 申请人员 */
    @Excel(name = "申请人员")
    private String sqry;

    /** OA/AD账号 */
    @Excel(name = "OA/AD账号")
    private String zh;

    /** 人员编号 */
    @Excel(name = "人员编号")
    private String rybh;

    /** 隶属公司 */
    @Excel(name = "隶属公司")
    private String lsgs;

    /** 隶属部门 */
    @Excel(name = "隶属部门")
    private String deptPath;

    /** 申请日期 */
    @Excel(name = "申请日期")
    private String sqrq;

    @TableField(exist = false)
    private String beginDatetime;

    @TableField(exist = false)
    private String endDatetime;

    @TableField(exist = false)
    private String sqrqSort;

    /** 剩余年假(天) */
    @Excel(name = "剩余年假(天)")
    private String synj;

    /** 隶属项目 */
    @Excel(name = "隶属项目")
    private String lsxm;

    /** 项目经理 */
    @Excel(name = "项目经理")
    private String xmjl;

    /** 剩余调休(天) */
    @Excel(name = "剩余调休(天)")
    private String sytx;

    /** 请假事由 */
    @Excel(name = "请假事由")
    private String qjsy;

    /** 本年额度(天) */
    @Excel(name = "本年额度(天)")
    private String bned;

    /** 上年结余年假(天) */
    @Excel(name = "上年结余年假(天)")
    private String snjy;

    /** 本年已用年假(天) */
    @Excel(name = "本年已用年假(天)")
    private String bnyynj;

    /** 本年已用(待休) */
    @Excel(name = "本年已用(待休)")
    private String bnyydx;

    /** 本月已用(待休) */
    @Excel(name = "本月已用(待休)")
    private String yyydx;

    /** 本月新增(加班) */
    @Excel(name = "本月新增(加班)")
    private String byxzjb;

    /** 上年结余(调休) */
    @Excel(name = "上年结余(调休)")
    private String snjydx;

    /** 本年新增(加班) */
    @Excel(name = "本年新增(加班)")
    private String bnxzjb;

    /** 天数合计 */
    @Excel(name = "天数合计")
    private String tshj;

    /** 请假类型 */
    @Excel(name = "请假类型")
    private String qjlx;

    /** 开始日期 */
    @Excel(name = "开始日期")
    private String ksrq;

    /** 开始时间 */
    @Excel(name = "开始时间")
    private String kssj;

    /** 结束日期 */
    @Excel(name = "结束日期")
    private String jsrq;

    /** 结束时间 */
    @Excel(name = "结束时间")
    private String jssj;

    /** 请假时长（小时） */
    @Excel(name = "请假时长", readConverterExp = "小=时")
    private String qjxss;

    /** 请假天数（天） */
    @Excel(name = "请假天数", readConverterExp = "天=")
    private String qjsc;

    /** 是否删除 */
    @TableLogic
    private String isDeleted;



}
