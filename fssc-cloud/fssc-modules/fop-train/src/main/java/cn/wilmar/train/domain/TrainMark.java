package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;
import lombok.Getter;

import java.util.Date;
import java.util.List;

/**
 * 员工积分档案对象 train_mark
 *
 * @author shijunyi
 * @date 2024-05-17
 */
@Data
@TableName("train_mark")
public class TrainMark extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 序号 */
    private String id;

    /**  */
    private Long userId;

    /**  */
    private Long deptId;
    @Getter
    @TableField(exist = false)
    private List deptList;

    /** 姓名 */
    @Excel(name = "姓名")
    private String userName;

    /** 部门 */
    @Excel(name = "部门",type = Excel.Type.EXPORT)
    private String mydept;

    /** 组别 */
    @Excel(name = "组别",type = Excel.Type.EXPORT)
    private String myteam;

    /** 变更时间 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    @Excel(name = "变更时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date datetime;

    @TableField(exist = false)
    private String datetimeSort;

    /** 变更类型 */
    @Excel(name = "变更类型",readConverterExp = "1=积分,2=兑换")
    private String type;

    /** 变更分值 */
    @Excel(name = "变更分值",cellType = Excel.ColumnType.NUMERIC)
    private Long mark;

    /** 积分大类 */
    @Excel(name = "积分大类",readConverterExp = "1=创新提案,2=文化建设,3=学习成长,4=举贤纳士")
    private String bigType;

    /** 积分小类 */
    @Excel(name = "积分小类",readConverterExp = "1=标准优化,2=公司活动,3=人才培养,4=系统优化,5=线上选修,6=员工投稿,7=管理意见,8=线上互动,9=人才引荐,10=自媒体宣传")
    private String smallType;

    /** 变更详情 */
    @Excel(name = "变更详情")
    private String detail;

    /** 操作人 */
    @Excel(name = "操作人",type = Excel.Type.EXPORT)
    private String person;

    /** 是否删除 */
    @TableLogic
    private String isDeleted;

    /** 乐观锁版本号 */
    @Version
    private Long version;



}
