package com.ruoyi.common.core.domain.idoc;

import com.baomidou.mybatisplus.annotation.TableField;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: MULE定义的结构中通用字段，不知道具体含义
 * @date 2023/12/21 14:53
 */
@Data
public class IdocBase extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = -3314247786383322375L;

    @TableField(exist = false)
    private String includeFlag;
    @TableField(exist = false)
    private String minoccur;
    @TableField(exist = false)
    private String type;
    @TableField(exist = false)
    private String order;
}
