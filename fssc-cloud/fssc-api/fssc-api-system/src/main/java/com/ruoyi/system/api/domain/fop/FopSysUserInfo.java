package com.ruoyi.system.api.domain.fop;

import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 电子档案
 * 
 * @author ruoyi
 */
@Data
public class FopSysUserInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private Long id;

    private Long userId;

    private String userName;
    
    private String type;

    private String  url;

    /** 是否删除 */
    private String isDeleted;
}
