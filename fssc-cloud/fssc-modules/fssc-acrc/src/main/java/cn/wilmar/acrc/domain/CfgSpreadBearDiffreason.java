package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 差异承担方差异原因配置表
 * @author xinpu
 * @TableName cfg_spread_bear_diffreason
 */
@TableName(value ="cfg_spread_bear_diffreason")
@Data
public class CfgSpreadBearDiffreason extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     * 序号
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 差异承担方
     */
    private String bear;
    /**
     * 差异原因
     */
    private String diffReason;
    /**
     * 是否前置流程（0-false, 1-true）
     */
    private Boolean advance;
    /**
     * 1.0（0-false, 1-true）
     */
    private Boolean noAdvance;
}