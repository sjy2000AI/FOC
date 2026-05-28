package cn.wilmar.system.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * proInfoFile对象 project_info_file
 * 
 * @author lujunda
 * @date 2024-12-09
 */
@Data
public class ProjectInfoFile extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;

    /** rpa项目主键 */
    @Excel(name = "rpa项目主键")
    private String projectId;

    /** 文档地址 */
    @Excel(name = "文档地址")
    private String fileUrl;

    /** 是否删除0为否 */
    @TableLogic
    private String isDeleted;



}
