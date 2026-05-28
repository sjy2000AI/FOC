package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 上传附件模板对象 work_upload_info
 * 
 * @author kongjie
 * @date 2025-06-26
 */
@Data
@TableName("work_upload_info")
public class UploadInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 文件名称 */
    @Excel(name = "文件名称")
    private String type;

    /** 附件url */
    @Excel(name = "附件url")
    private String url;

    /** 是否删除 */
    @TableLogic
    private String isDeleted;

    /** 乐观锁版本号 */
    private Long version;



}
