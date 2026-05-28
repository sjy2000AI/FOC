package cn.wilmar.train.domain;

import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 通知公告表 sys_notice
 *
 * @author ruoyi
 */
@Data
public class FileInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private String id;

    private String uploadId;

    private String  url;

    private String isDeleted;

}
