package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 审核结果界面切换对象 work_audit_screen_toggle
 * 
 * @author kongjie
 * @date 2024-01-29
 */
@Data
public class AuditScreenToggle extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 流程类型 */
    @Excel(name = "流程类型")
    private String processType;

    /** 流程类型描述 */
    @Excel(name = "流程类型描述")
    private String peocessTypeDesc;

    /** 业务类型 */
    @Excel(name = "业务类型")
    private String businessType;

    /** 业务类型描述 */
    @Excel(name = "业务类型描述")
    private String businessTypeDesc;

    /** 审核界面版本 */
    @Excel(name = "审核界面版本")
    private String screenVersion;

    /** 跳转地址 */
    @Excel(name = "跳转地址")
    private String toggleUrl;

    /** 乐观锁版本号 */
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    private String isDeleted;



}
