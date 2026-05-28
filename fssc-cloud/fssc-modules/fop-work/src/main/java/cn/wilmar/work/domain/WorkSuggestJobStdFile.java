package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 改善建议-作业标准变更标准文件名称
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("work_suggest_job_std_file")
public class WorkSuggestJobStdFile extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 标准文件名称 */
    @Excel(name = "标准文件名称")
    private String itemName;

    /** 0正常 1停用 */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用", type = Excel.Type.EXPORT)
    private String status;

    @TableLogic(value = "0", delval = "1")
    private String isDeleted;
}
