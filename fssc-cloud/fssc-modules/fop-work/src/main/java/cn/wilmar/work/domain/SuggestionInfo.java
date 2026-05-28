package cn.wilmar.work.domain;

import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 通知公告表 sys_notice
 *
 * @author ruoyi
 */
@Data
public class SuggestionInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private String id;

    private String suggestionNumber;

    private String  url;

    private String isDeleted;

}
