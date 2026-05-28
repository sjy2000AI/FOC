package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 智能审核字段描述映射对象 work_audit_reflect
 * 
 * @author kongjie
 * @date 2024-04-08
 */
@Data
public class AuditReflect extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 字段组 */
    @Excel(name = "字段组")
    private String reflectGroup;

    /** 映射字段 */
    @Excel(name = "映射字段")
    private String reflectField;

    /** 映射描述 */
    @Excel(name = "映射描述")
    private String reflectDesc;

    /** 乐观锁版本号 */
    @Version
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic
    private String isDeleted;



}
