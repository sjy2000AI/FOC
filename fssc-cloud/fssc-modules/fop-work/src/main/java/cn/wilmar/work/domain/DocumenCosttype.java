package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 费用小类主数据维护对象 work_documen_costtype
 * 
 * @author shijunyi
 * @date 2024-12-23
 */
@Data
public class DocumenCosttype extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private String id;

    /** 费用小类 */
    @Excel(name = "费用小类")
    private String costtype;

    /** 费用小类描述 */
    @Excel(name = "费用小类描述")
    private String costtypeName;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    /** 乐观锁版本号 */
    @Version
    private Long version;



}
