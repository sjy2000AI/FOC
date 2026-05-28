package cn.wilmar.system.domain;

import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 通知公告表 sys_notice
 *
 * @author ruoyi
 */
@Data
public class SysNoticeInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long noticeId;

    private String  url;

    private String isDeleted;

}
