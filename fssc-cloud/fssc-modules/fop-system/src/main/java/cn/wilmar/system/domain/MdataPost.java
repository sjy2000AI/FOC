package cn.wilmar.system.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * SU客服排班对象 mdata_post
 * 
 * @author lujunda
 * @date 2025-09-28
 */
@Data
public class MdataPost extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 排班分类 */
    @Excel(name = "排班分类")
    private String scheduleType;

    /** 状态 */
    @Excel(name = "状态")
    private String scheduleStates;

    /** 账号状态（0：下线，1：上线，2：测试，3：试运行） */
    @Excel(name = "账号状态", readConverterExp = "0=：下线，1：上线，2：测试，3：试运行")
    private String scheduleDesc;

    /** $column.columnComment */
    @Excel(name = "${comment}", readConverterExp = "$column.readConverterExp()")
    private Long amNum;

    /** $column.columnComment */
    @Excel(name = "${comment}", readConverterExp = "$column.readConverterExp()")
    private Long pmNum;

    /** 乐观锁版本号 */
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic
    private String isDeleted;



}
