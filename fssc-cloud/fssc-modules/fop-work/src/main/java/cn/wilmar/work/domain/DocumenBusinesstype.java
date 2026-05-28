package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 业务类型主数据维护对象 work_documen_businesstype
 * 
 * @author shijunyi
 * @date 2024-12-23
 */
@Data
public class DocumenBusinesstype extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private String id;

    /** 业务类型 */
    @Excel(name = "业务类型")
    private String businesstype;

    /** 业务类型描述 */
    @Excel(name = "业务类型描述")
    private String businesstypeName;

    /** 对应部门描述 */
    @Excel(name = "对应部门描述")
    private String dept;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    /** 乐观锁版本号 */
    @Version
    private Long version;



}
