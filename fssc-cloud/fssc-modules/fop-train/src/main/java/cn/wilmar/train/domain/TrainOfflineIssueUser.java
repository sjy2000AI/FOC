package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

@Data
@TableName("train_offline_issue_user")
public class TrainOfflineIssueUser extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 对应标签 */
    private String relatedId;
    /** 员工姓名 */
    @Excel(name = "员工姓名")
    private String userName;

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

    /** 培训标签 */
    @Excel(name = "培训性质")
    private Integer courseLabel;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    /** 乐观锁版本号 */
    private Long version;



}
