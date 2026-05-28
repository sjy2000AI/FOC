package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.Version;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 其他作业代办对象 work_npending
 * 
 * @author KongJie
 * @date 2023-09-11
 */
@Data
public class WorkNpending extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long userId;

    /** 系统代码标识 */
    private String systemId;

    /** 系统名称 */
    @Excel(name = "系统名称")
    private String systemName;

    /** 代办数量 */
    @Excel(name = "代办数量")
    private Long pendingNum;

    /** 是否删除【1是 0否】 */
    private Integer isDeleted;

    //系统url
    private String systemUrl;

    @Version
    private String version;

}
