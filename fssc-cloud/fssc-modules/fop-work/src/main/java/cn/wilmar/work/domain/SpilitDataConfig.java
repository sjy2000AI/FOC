package cn.wilmar.work.domain;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 拆分配置对象 work_spilit_data_config
 * 
 * @author shijunyi
 * @date 2025-01-13
 */
@Data
public class SpilitDataConfig extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**id*/
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 数据开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "数据开始时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date dataStartTime;

    /** 数据结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "数据结束时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date dataEndTime;

    /** 表类型 */
    @Excel(name = "表类型")
    private String dataTableType;

    /** 数据保存新表名 */
    @Excel(name = "数据保存新表名")
    private String dataTableName;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    /** 乐观锁版本号 */
    @Version
    private Long version;



}
