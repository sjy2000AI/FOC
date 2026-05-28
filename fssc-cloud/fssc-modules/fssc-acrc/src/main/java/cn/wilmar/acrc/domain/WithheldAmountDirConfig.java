package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 暂扣款目录配置表
 *
 * @TableName withheld_amount_dir_config
 */
@EqualsAndHashCode(callSuper = true)
@TableName(value = "withheld_amount_dir_config")
@Data
public class WithheldAmountDirConfig extends BaseEntity implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 集团
     */
    @Excel(name = "集团")
    private String grp;

    /**
     * 系统代码
     */
    @Excel(name = "系统代码")
    private String systemCode;

    /**
     * 系统名称
     */
    @Excel(name = "系统名称")
    private String systemTxt;

    /**
     * 客户代码
     */
    @Excel(name = "客户代码")
    private String customerCode;

    /**
     * 客户名称
     */
    @Excel(name = "客户名称")
    private String customerTxt;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
