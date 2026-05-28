package cn.wilmar.work.domain;

import java.time.LocalDateTime;
import java.util.Date;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 模块上线时间配置对象 work_module_config
 * 
 * @author lujunda
 * @date 2025-05-16
 */
@Data
public class ModuleConfig extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 服务名称 */
    @Excel(name = "服务名称")
    private String moduleService;

    /** 模块名称 */
    @Excel(name = "模块名称")
    private String moduleDetail;

    /** 上线时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "上线时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime onlineTime;

    /** 乐观锁版本号 */
    @Version
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic
    private String isDeleted;



}
