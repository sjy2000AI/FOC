package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

import java.math.BigDecimal;

/**
 * 抓单量配置对象 work_documen_fetch
 * 
 * @author kongjie
 * @date 2024-01-14
 */
@Data
public class DocumenFetch extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 控制内容 */
    @Excel(name = "控制内容")
    private String controlContent;

    /** 单位 */
    @Excel(name = "单位")
    private String unit;

    /** 数值 */
    @Excel(name = "数值")
    private BigDecimal value;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    @Version
    private String version;

}
