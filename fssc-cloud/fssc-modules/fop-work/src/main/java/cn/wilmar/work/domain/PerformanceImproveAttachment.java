package cn.wilmar.work.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 绩效改进附件对象 work_performance_improve_attachment
 * 
 * @author lujunda
 * @date 2025-12-30
 */
@Data
public class PerformanceImproveAttachment extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 改进计划单号 */
    @Excel(name = "改进计划单号")
    private String improveNumber;

    /** 面谈记录文件 */
    @Excel(name = "面谈记录文件")
    private String fileUrl;

    /** 文件大小 */
    @Excel(name = "文件大小")
    private String size;

    /** 推送轮次 */
    @Excel(name = "推送轮次")
    private String pushTimes;

    /** 乐观锁版本号 */
    @Version
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic
    private String isDeleted;



}
