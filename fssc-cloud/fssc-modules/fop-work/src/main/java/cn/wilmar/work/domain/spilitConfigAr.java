package cn.wilmar.work.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * AR单据分单规则配置对象 work_spilit_config_ar
 * 
 * @author lujunda
 * @date 2026-02-12
 */
@Data
public class spilitConfigAr extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private String id;

    /** 集团 */
    @Excel(name = "集团")
    private String groupName;

    /** 系统代码 */
    @Excel(name = "系统")
    private String systemCode;

    /** 系统名称 */
    @Excel(name = "系统名称",type = Excel.Type.EXPORT)
    private String systemName;

    /** 客户 */
    @Excel(name = "客户")
    private String client;

    /** 客户名称 */
    @Excel(name = "客户名称", type = Excel.Type.EXPORT)
    private String clientName;

    /** 是否删除 */
    private String isDeleted;

    /** 乐观锁版本号 */
    private Long version;

}
