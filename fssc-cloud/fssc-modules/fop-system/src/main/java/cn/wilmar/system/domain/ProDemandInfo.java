package cn.wilmar.system.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

import java.util.Date;

/**
 * 需求信息文件存储对象 pro_demand_info
 * 
 * @author lujunda
 * @date 2024-12-09
 */
@Data
public class ProDemandInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long projectInfoId;

    /** 外键 */
    @Excel(name = "外键")
    private String id;

    /** 文件地址 */
    @Excel(name = "文件地址")
    private String fileUrl;

    /** 是否删除 */
    @TableLogic
    private String isDeleted;

    /** 创建时间 */
    private Date createTime;

    /** 创建人员 */
    private String createBy;

    /** 更新时间 */
    private Date updateTime;

    /** 更新人员 */
    private String updateBy;
}
