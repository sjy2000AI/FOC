package cn.wilmar.work.domain;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 单据类型主数据对象 work_documen_mdata
 * 
 * @author kongjie
 * @date 2024-01-25
 */
@Data
@TableName("work_documen_mdata")
public class WorkDocumenMdata extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    @Excel(name = "单据类型编码")
    private String documentTypeCode;

    @TableField("epm_raw_code")
    @Excel(name = "EPM源单据类型编码")
    private String epmTypeCode;

    /** 单据类型 */
    @Excel(name = "单据类型")
    private String documentTypeDesc;

    /** 循环明细 */
    @Excel(name = "循环明细")
    private String loopDetail;

    /** 组别 */
    @Excel(name = "组别")
    private String documentTeam;

    /** 部门 */
    @Excel(name = "部门")
    private String documentDept;

    /** 抓单系数 */
    @Excel(name = "抓单系数")
    private BigDecimal fetchDocuParam;

    /** 剩余待办系数 */
    @Excel(name = "剩余待办系数")
    private BigDecimal pendingParam;

    /** 剩余待办系数 */
    private String sortKeyOne;

    /** 乐观锁版本号 */
    private Long version;

    /** 是否删除 */
    @TableLogic
    private String isDeleted;
}
