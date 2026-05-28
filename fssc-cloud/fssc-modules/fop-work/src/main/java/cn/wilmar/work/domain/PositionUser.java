package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 支付安全用户对象 work_position_user
 * 
 * @author kongjie
 * @date 2025-05-19
 */
@Data
public class PositionUser extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 员工编号 */
    @Excel(name = "员工编号")
    private String userCode;

    /** 扫码用户名称 */
    @Excel(name = "扫码用户域账号",type = Excel.Type.EXPORT)
    @TableField(exist = false)
    private String userName;

    /** 扫码用户名称 */
    @Excel(name = "扫码用户名称",type = Excel.Type.EXPORT)
    @TableField(exist = false)
    private String nickName;

    /** 是否删除 */
    @TableLogic
    private Integer isDeleted;

    /** 乐观锁版本号 */
    @Version
    private Integer version;


}
