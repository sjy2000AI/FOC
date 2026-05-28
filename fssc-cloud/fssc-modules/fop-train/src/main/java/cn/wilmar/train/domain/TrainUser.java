package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 人员管理对象 train_user
 *
 * @author shijunyi
 * @date 2023-12-28
 */
@Data
@TableName("train_user")
public class TrainUser extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 序号 */
    private Long id;

    /** 对应标签 */
    @Excel(name = "对应标签")
    private String labelId;

    /** 用户id */
    private Long userId;

    /** 部门id */
    private Long deptId;

    /** 员工姓名 */
    @Excel(name = "员工姓名")
    private String nickName;

    /** 员工编号 */
    @Excel(name = "员工编号")
    private String userCode;

    /** 所属公司 */
    @Excel(name = "所属公司")
    private String myCompany;

    /** 所属部门 */
    @Excel(name = "所属部门")
    private String myDept;

    /** 所属组别 */
    @Excel(name = "所属组别")
    private String myTeam;

    /** 所属岗位 */
    @Excel(name = "所属岗位")
    private String myPost;

    /** 所属层级 */
    @Excel(name = "所属层级")
    private String myLevel;

    /** 员工状态 */
    @Excel(name = "员工状态")
    private String status;

    /** 培训标签 */
    @Excel(name = "培训标签")
    private String courseLabel;

    /** 是否删除 */
    private String isDeleted;



}
