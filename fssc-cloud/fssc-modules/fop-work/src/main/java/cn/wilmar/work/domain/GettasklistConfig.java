package cn.wilmar.work.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 多部门用户配置对象 work_gettasklist_config
 * 
 * @author lujunda
 * @date 2026-04-01
 */
@Data
public class GettasklistConfig extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private String id;

    /** 员工编码 */
    @Excel(name = "员工编码")
    private String userCode;

    /** 角色ID */
    @Excel(name = "角色ID")
    private Long roleId;

    /** 部门名称 */
    @Excel(name = "部门名称")
    private String deptName;

    /** 是否删除 */
    @TableLogic
    private String isDeleted;

    /** 乐观锁版本号 */
    @Version
    private Long version;



}
