package cn.wilmar.work.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 质量抽检主数据维护对象 work_quality_sampling_mdata
 * 
 * @author lujunda
 * @date 2026-02-24
 */
@Data
public class QualitySamplingMdata extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 项目分类 */
    @Excel(name = "项目分类")
    private String projectCategory;

    /** 抽检项目名称 */
    @Excel(name = "抽检项目名称")
    private String samplingProjectName;

    /** 乐观锁版本号 */
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    private String isDeleted;



}
